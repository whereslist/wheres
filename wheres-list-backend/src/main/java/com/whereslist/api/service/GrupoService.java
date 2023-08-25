package com.whereslist.api.service;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import com.whereslist.api.exception.RecordNotFoundException;
import com.whereslist.api.model.Division;
import com.whereslist.api.model.Grupo;
import com.whereslist.api.repository.GrupoRepository;

@Validated
@Service
public class GrupoService {
	private final GrupoRepository grupoRepository;
	private final DivisionService divisionService;

	public GrupoService(GrupoRepository grupoRepository, DivisionService divisionService) {
		this.grupoRepository = grupoRepository;
		this.divisionService = divisionService;
	}

	public Page<Grupo> listPageable(Pageable pageable) {
		return grupoRepository.findAll(pageable);
	}

	public List<Grupo> list() {
		return grupoRepository.findAll();
	}

	public List<Grupo> listByLanguage(String languageCode) {
		return grupoRepository.findByTextTranslationsLanguageLanguageCode(languageCode);
	}

	public List<Grupo> listByDivision(Long divisionId) {
		Division division = divisionService.findById(divisionId)
				.orElseThrow(() -> new RecordNotFoundException(divisionId));
		return grupoRepository.findByDivision(division);
	}

	public List<Grupo> listByDivisionAndLanguage(Long divisionId, String languageCode) {
		Division division = divisionService.findById(divisionId)
				.orElseThrow(() -> new RecordNotFoundException(divisionId));
		return grupoRepository.findByDivisionAndTextTranslationsLanguageLanguageCode(division, languageCode);
	}

	public Optional<Grupo> findById(Long id) {
		return grupoRepository.findById(id);
	}
}
