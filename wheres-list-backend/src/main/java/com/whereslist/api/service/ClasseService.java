package com.whereslist.api.service;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import com.whereslist.api.model.Classe;
import com.whereslist.api.model.Grupo;
import com.whereslist.api.repository.ClasseRepository;
import com.whereslist.api.repository.GrupoRepository;

import jakarta.persistence.EntityNotFoundException;

@Validated
@Service
public class ClasseService {
	private final ClasseRepository classeRepository;
	private final GrupoRepository grupoRepository;
	
	public ClasseService(ClasseRepository classeRepository, GrupoRepository grupoRepository) {
		this.classeRepository = classeRepository;
		this.grupoRepository = grupoRepository;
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

	public List<Classe> listByGrupo(Long groupId) {
		Grupo grupo = grupoRepository.findById(groupId)
				.orElseThrow(() -> new EntityNotFoundException("Grupo not found with ID: " + groupId));
		return classeRepository.findByGrupo(grupo);
	}

	public List<Classe> listByGrupoAndLanguage(Long grupoId, String languageCode) {
		Grupo grupo = grupoRepository.findById(grupoId)
				.orElseThrow(() -> new EntityNotFoundException("Grupo not found with ID: " + grupoId));
		return classeRepository.findByGrupoAndTextTranslationsLanguageLanguageCode(grupo, languageCode);
	}

	public Optional<Classe> findById(Long id) {
		return classeRepository.findById(id);
	}
}
