package com.whereslist.api.service;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import com.whereslist.api.exception.AccessForbiddenException;
import com.whereslist.api.exception.RecordNotFoundException;
import com.whereslist.api.model.OpeningHour;
import com.whereslist.api.model.Place;
import com.whereslist.api.repository.OpeningHourRepository;
import com.whereslist.api.repository.PlaceRepository;

@Validated
@Service
public class OpeningHourService {
	private final OpeningHourRepository openingHourRepository;
	private final PlaceRepository placeRepository;

	public OpeningHourService(OpeningHourRepository openingHourRepository, PlaceRepository placeRepository) {
		this.openingHourRepository = openingHourRepository;
		this.placeRepository = placeRepository;
	}

	public Page<OpeningHour> listPageable(Pageable pageable) {
		return openingHourRepository.findAll(pageable);
	}

	public List<OpeningHour> list() {
		return openingHourRepository.findAll();
	}

	public List<OpeningHour> listForPlace(Long placeId) {
		Place place = placeRepository.findById(placeId).orElseThrow(() -> new RecordNotFoundException(placeId));

		return place.getInformation().getSchedule().getOpeningHours();
	}

	public Optional<OpeningHour> findById(Long id) {
		return openingHourRepository.findById(id);
	}

	@Transactional
	public OpeningHour createForPlace(Long placeId, OpeningHour openingHour, Authentication authentication) {

		boolean isAdmin = authentication.getAuthorities().stream()
				.anyMatch(grantedAuthority -> grantedAuthority.getAuthority().equals("ROLE_ADMIN"));

		Place place = placeRepository.findById(placeId).orElseThrow(() -> new RecordNotFoundException(placeId));

		if (place.getFilter().isRequested() && !isAdmin) {
			throw new AccessForbiddenException();
		}

		place.getInformation().getSchedule().addOpeningHours(openingHour.getDayOfWeek(), openingHour);

		return openingHourRepository.save(openingHour);
	}

	public OpeningHour update(Long openingHourId, Long placeId, OpeningHour updatedOpeningHour,
			Authentication authentication) {

		boolean isAdmin = authentication.getAuthorities().stream()
				.anyMatch(grantedAuthority -> grantedAuthority.getAuthority().equals("ROLE_ADMIN"));

		Place place = placeRepository.findById(placeId).orElseThrow(() -> new RecordNotFoundException(placeId));

		if (place.getFilter().isRequested() && !isAdmin) {
			throw new AccessForbiddenException();
		}

		OpeningHour openingHour = openingHourRepository.findById(openingHourId)
				.orElseThrow(() -> new RecordNotFoundException(openingHourId));

		openingHour.setDayOfWeek(updatedOpeningHour.getDayOfWeek());
		openingHour.setOpeningTime(updatedOpeningHour.getOpeningTime());
		openingHour.setClosingTime(updatedOpeningHour.getClosingTime());

		return openingHourRepository.save(openingHour);
	}

	public void deleteForPlace(Long openingHourId, Long placeId, Authentication authentication) {

		boolean isAdmin = authentication.getAuthorities().stream()
				.anyMatch(grantedAuthority -> grantedAuthority.getAuthority().equals("ROLE_ADMIN"));

		Place place = placeRepository.findById(placeId).orElseThrow(() -> new RecordNotFoundException(placeId));

		if (place.getFilter().isRequested() && !isAdmin) {
			throw new AccessForbiddenException();
		}

		OpeningHour openingHour = openingHourRepository.findById(openingHourId)
				.orElseThrow(() -> new RecordNotFoundException(openingHourId));

		place.getInformation().getSchedule().removeOpeningHours(openingHour.getDayOfWeek(), openingHour);

		openingHourRepository.delete(openingHour);
	}
}
