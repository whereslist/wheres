package com.whereslist.api.service;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import com.whereslist.api.model.Category;
import com.whereslist.api.model.Classe;
import com.whereslist.api.repository.CategoryRepository;
import com.whereslist.api.repository.ClasseRepository;

import jakarta.persistence.EntityNotFoundException;

@Validated
@Service
public class CategoryService {
	private final CategoryRepository categoryRepository;
	private final ClasseRepository classeRepository;

	public CategoryService(CategoryRepository categoryRepository, ClasseRepository classeRepository) {
		this.categoryRepository = categoryRepository;
		this.classeRepository = classeRepository;
	}

	public Page<Category> listPageable(Pageable pageable) {
		return categoryRepository.findAll(pageable);
	}

	public List<Category> list() {
		return categoryRepository.findAll();
	}
	
	public List<Category> listByLanguage(String languageCode) {
	    return categoryRepository.findByTextTranslationsLanguageLanguageCode(languageCode);
	}

	public List<Category> listByClasse(Long classeId) {
		Classe classe = classeRepository.findById(classeId)
				.orElseThrow(() -> new EntityNotFoundException("Classe not found with ID: " + classeId));
		return categoryRepository.findByClasse(classe);
	}

	public List<Category> listByClasseAndLanguage(Long classeId, String languageCode) {
		Classe classe = classeRepository.findById(classeId)
				.orElseThrow(() -> new EntityNotFoundException("Grupo not found with ID: " + classeId));
		return categoryRepository.findByClasseAndTextTranslationsLanguageLanguageCode(classe, languageCode);
	}

	public Optional<Category> findById(Long id) {
		return categoryRepository.findById(id);
	}
}
