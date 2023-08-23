package com.whereslist.api.service;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import com.whereslist.api.model.Grupo;
import com.whereslist.api.repository.GrupoRepository;

@Validated
@Service
public class GrupoService {
	private final GrupoRepository grupoRepository;
	
	public GrupoService(GrupoRepository grupoRepository) {
		this.grupoRepository = grupoRepository;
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
	
	public Optional<Grupo> findById(Long id) {
		return grupoRepository.findById(id);
	}
}
