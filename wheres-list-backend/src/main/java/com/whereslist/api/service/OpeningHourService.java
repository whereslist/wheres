package com.whereslist.api.service;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import com.whereslist.api.exception.RecordNotFoundException;
import com.whereslist.api.model.Establishment;
import com.whereslist.api.model.OpeningHour;
import com.whereslist.api.repository.EstablishmentRepository;
import com.whereslist.api.repository.OpeningHourRepository;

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
				.orElseThrow(() -> new RecordNotFoundException(establishmentId));

		return establishment.getOpeningHours();
	}

	public Optional<OpeningHour> findById(Long id) {
		return openingHourRepository.findById(id);
	}

	public OpeningHour createForEstablishment(Long establishmentId, OpeningHour openingHour) {
		Establishment establishment = establishmentRepository.findById(establishmentId)
				.orElseThrow(() -> new RecordNotFoundException(establishmentId));
		establishment.addOpeningHours(openingHour.getDayOfWeek(), openingHour);

		return openingHourRepository.save(openingHour);
	}

	public OpeningHour update(Long openingHourId, OpeningHour updatedOpeningHour) {
		OpeningHour openingHour = openingHourRepository.findById(openingHourId)
				.orElseThrow(() -> new RecordNotFoundException(openingHourId));

		openingHour.setDayOfWeek(updatedOpeningHour.getDayOfWeek());
		openingHour.setOpeningTime(updatedOpeningHour.getOpeningTime());
		openingHour.setClosingTime(updatedOpeningHour.getClosingTime());

		return openingHourRepository.save(openingHour);
	}

	public void deleteForEstablishment(Long openingHourId, Long establishmentId) {
		Establishment establishment = establishmentRepository.findById(establishmentId)
				.orElseThrow(() -> new RecordNotFoundException(establishmentId));

		OpeningHour openingHour = openingHourRepository.findById(openingHourId)
				.orElseThrow(() -> new RecordNotFoundException(openingHourId));

		establishment.removeOpeningHours(openingHour.getDayOfWeek(), openingHour);

		openingHourRepository.delete(openingHour);
	}
}
