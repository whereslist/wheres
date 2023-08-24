package com.whereslist.api.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.whereslist.api.dto.CategoryDTO;
import com.whereslist.api.dto.mapper.CategoryMapper;
import com.whereslist.api.service.CategoryService;

import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@RestController
@RequestMapping("/api")
public class CategoryController {
	private final CategoryService categoryService;
	private final CategoryMapper categoryMapper;

	public CategoryController(CategoryService categoryService, CategoryMapper categoryMapper) {
		this.categoryService = categoryService;
		this.categoryMapper = categoryMapper;
	}

	@GetMapping("/categories")
	public @ResponseBody List<CategoryDTO> list() {
		return categoryService.list().stream().map(categoryMapper::toDTO).toList();
	}

	@GetMapping("/categories/{categoryId}")
	public ResponseEntity<CategoryDTO> findById(@PathVariable @NotNull @Positive Long categoryId) {
		CategoryDTO category = categoryService.findById(categoryId).map(categoryMapper::toDTO)
				.orElseThrow(() -> new EntityNotFoundException("Category not found with ID: " + categoryId));
		return ResponseEntity.ok(category);
	}

	@GetMapping("/categories/lang/{languageCode}")
	public @ResponseBody List<CategoryDTO> listByLanguage(@PathVariable @NotNull String languageCode,
			@RequestParam(value = "lang", required = false) String langParam) {
		if (langParam != null) {
			throw new IllegalArgumentException("Request was not well informed.");
		}
		return categoryService.listByLanguage(languageCode).stream().map(categoryMapper::toDTO).toList();
	}

	@GetMapping("/sections/{sectionId}/divisions/{divisionId}/groups/{groupId}/classes/{classeId}/categories")
	public @ResponseBody List<CategoryDTO> listByClasse(@PathVariable @NotNull @Positive Long sectionId,
			@PathVariable @NotNull @Positive Long divisionId, @PathVariable @NotNull @Positive Long groupId,
			@PathVariable @NotNull @Positive Long classeId) {
		return categoryService.listByClasse(classeId).stream().map(categoryMapper::toDTO).toList();
	}

	@GetMapping("/sections/{sectionId}/divisions/{divisionId}/groups/{groupId}/classes/{classeId}/categories/{id}")
	public ResponseEntity<CategoryDTO> findByClasseAndId(@PathVariable @NotNull @Positive Long id) {
		CategoryDTO category = categoryService.findById(id).map(categoryMapper::toDTO)
				.orElseThrow(() -> new EntityNotFoundException("Category not found with ID: " + id));
		return ResponseEntity.ok(category);
	}

	@GetMapping("/sections/{sectionId}/divisions/{divisionId}/groups/{groupId}/classes/{classeId}/categories/lang/{languageCode}")
	public @ResponseBody List<CategoryDTO> listByClasseAndLanguage(@PathVariable @NotNull @Positive Long sectionId,
			@PathVariable @NotNull @Positive Long divisionId, @PathVariable @NotNull @Positive Long groupId,
			@PathVariable @NotNull String languageCode,
			@RequestParam(value = "lang", required = false) String langParam) {
		return categoryService.listByClasseAndLanguage(groupId, languageCode).stream().map(categoryMapper::toDTO)
				.toList();
	}

}
