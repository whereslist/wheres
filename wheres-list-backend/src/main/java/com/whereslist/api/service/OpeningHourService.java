package com.whereslist.api.service;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import com.whereslist.api.model.Establishment;
import com.whereslist.api.model.OpeningHour;
import com.whereslist.api.repository.EstablishmentRepository;
import com.whereslist.api.repository.OpeningHourRepository;

import jakarta.persistence.EntityNotFoundException;

@Validated
@Service
public class OpeningHourService {
	private final OpeningHourRepository openingHourRepository;
	private final EstablishmentRepository establishmentRepository;

	public OpeningHourService(OpeningHourRepository openingHourRepository,
			EstablishmentRepository establishmentRepository) {
		this.openingHourRepository = openingHourRepository;
		this.establishmentRepository = establishmentRepository;
	}

	public Page<OpeningHour> listPageable(Pageable pageable) {
		return openingHourRepository.findAll(pageable);
	}

	public List<OpeningHour> list() {
		return openingHourRepository.findAll();
	}

	public List<OpeningHour> listForEstablishment(Long establishmentId) {
		Establishment establishment = establishmentRepository.findById(establishmentId)
				.orElseThrow(() -> new EntityNotFoundException("Establishment not found with ID: " + establishmentId));

		return establishment.getOpeningHours();
	}

	public Optional<OpeningHour> findById(Long id) {
		return openingHourRepository.findById(id);
	}

	public OpeningHour createForEstablishment(Long establishmentId, OpeningHour openingHour) {
		Establishment establishment = establishmentRepository.findById(establishmentId)
				.orElseThrow(() -> new EntityNotFoundException("Establishment not found with ID: " + establishmentId));
		establishment.addOpeningHours(openingHour.getDayOfWeek(), openingHour);

		return openingHourRepository.save(openingHour);
	}

	public OpeningHour update(Long openingHourId, OpeningHour updatedOpeningHour) {
		OpeningHour openingHour = openingHourRepository.findById(openingHourId)
				.orElseThrow(() -> new EntityNotFoundException("OpeningHour not found with ID: " + openingHourId));

		openingHour.setDayOfWeek(updatedOpeningHour.getDayOfWeek());
		openingHour.setOpeningTime(updatedOpeningHour.getOpeningTime());
		openingHour.setClosingTime(updatedOpeningHour.getClosingTime());

		return openingHourRepository.save(openingHour);
	}

	public void deleteForEstablishment(Long openingHourId, Long establishmentId) {
		Establishment establishment = establishmentRepository.findById(establishmentId)
				.orElseThrow(() -> new EntityNotFoundException("Establishment not found with ID: " + establishmentId));

		OpeningHour openingHour = openingHourRepository.findById(openingHourId)
				.orElseThrow(() -> new EntityNotFoundException("OpeningHour not found with ID: " + openingHourId));

		establishment.removeOpeningHours(openingHour.getDayOfWeek(), openingHour);

		openingHourRepository.delete(openingHour);
	}
}
