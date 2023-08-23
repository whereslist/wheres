package com.whereslist.api.service;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import com.whereslist.api.model.Division;
import com.whereslist.api.repository.DivisionRepository;

@Validated
@Service
public class DivisionService {
	private final DivisionRepository divisionRepository;

	public DivisionService(DivisionRepository divisionRepository) {
		this.divisionRepository = divisionRepository;
	}

	public Page<Division> listPageable(Pageable pageable) {
		return divisionRepository.findAll(pageable);
	}

	public List<Division> list() {
		return divisionRepository.findAll();
	}

	public List<Division> listByLanguage(String languageCode) {
	    return divisionRepository.findByTextTranslationsLanguageLanguageCode(languageCode);
	}

	public Optional<Division> findById(Long id) {
		return divisionRepository.findById(id);
	}
}
