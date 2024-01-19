package com.whereslist.api.service;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import com.whereslist.api.exception.RecordNotFoundException;
import com.whereslist.api.model.Category;
import com.whereslist.api.model.Division;
import com.whereslist.api.repository.CategoryRepository;

@Validated
@Service
public class CategoryService {
	private final CategoryRepository categoryRepository;
	private final DivisionService divisionService;

	public CategoryService(CategoryRepository categoryRepository, DivisionService divisionService) {
		this.categoryRepository = categoryRepository;
		this.divisionService = divisionService;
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

	public List<Category> listByDivision(Long divisionId) {
		Division division = divisionService.findById(divisionId)
				.orElseThrow(() -> new RecordNotFoundException(divisionId));
		return categoryRepository.findByDivision(division);
	}

	public List<Category> listByDivisionAndLanguage(Long divisionId, String languageCode) {
		Division division = divisionService.findById(divisionId)
				.orElseThrow(() -> new RecordNotFoundException(divisionId));
		return categoryRepository.findByDivisionAndTextTranslationsLanguageLanguageCode(division, languageCode);
	}

	public Optional<Category> findById(Long id) {
		return categoryRepository.findById(id);
	}
}
