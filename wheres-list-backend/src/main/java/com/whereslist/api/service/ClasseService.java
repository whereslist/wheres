package com.whereslist.api.service;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import com.whereslist.api.model.Classe;
import com.whereslist.api.repository.ClasseRepository;

@Validated
@Service
public class ClasseService {
	private final ClasseRepository classeRepository;
	
	public ClasseService(ClasseRepository classeRepository) {
		this.classeRepository = classeRepository;
	}

	public Page<Classe> listPageable(Pageable pageable) {
		return classeRepository.findAll(pageable);
	}

	public List<Classe> list() {
		return classeRepository.findAll();
	}
	
	public List<Classe> listByLanguage(String languageCode) {
	    return classeRepository.findByTextTranslationsLanguageLanguageCode(languageCode);
	}

	public Optional<Classe> findById(Long id) {
		return classeRepository.findById(id);
	}
}
