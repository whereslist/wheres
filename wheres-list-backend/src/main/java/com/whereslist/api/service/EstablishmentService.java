package com.whereslist.api.service;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import com.whereslist.api.model.Establishment;
import com.whereslist.api.repository.EstablishmentRepository;

@Validated
@Service
public class EstablishmentService {
	private final EstablishmentRepository establishmentRepository;

	public EstablishmentService(EstablishmentRepository establishmentRepository) {
		this.establishmentRepository = establishmentRepository;
	}

	public Page<Establishment> listPageable(Pageable pageable) {
		return establishmentRepository.findAll(pageable);
	}

	public List<Establishment> list() {
		return establishmentRepository.findAll();
	}

	public Optional<Establishment> findById(Long id) {
		return establishmentRepository.findById(id);
	}

	@Transactional
	public Establishment create(Establishment establishment) {
		return establishmentRepository.save(establishment);
	}

	public Optional<Establishment> update(Long id, Establishment establishment) {
		if (establishmentRepository.existsById(id)) {
			establishment.setId(id);
			return Optional.of(establishmentRepository.save(establishment));
		}
		return Optional.empty();
	}

	public boolean delete(Long id) {
		if (establishmentRepository.existsById(id)) {
			establishmentRepository.deleteById(id);
			return true;
		}
		return false;
	}

}
