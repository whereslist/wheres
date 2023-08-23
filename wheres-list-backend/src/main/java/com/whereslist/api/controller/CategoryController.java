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
@RequestMapping("/api/categories")
public class CategoryController {
	private final CategoryService categoryService;
	private final CategoryMapper categoryMapper;

	public CategoryController(CategoryService categoryService, CategoryMapper categoryMapper) {
		this.categoryService = categoryService;
		this.categoryMapper = categoryMapper;
	}

	@GetMapping
	public @ResponseBody List<CategoryDTO> list() {
		return categoryService.list().stream().map(categoryMapper::toDTO).toList();
	}

	@GetMapping("/lang/{languageCode}")
	public @ResponseBody List<CategoryDTO> listByLanguage(@PathVariable @NotNull String languageCode,
			@RequestParam(value = "lang", required = false) String langParam) {
		if (langParam != null) {
			throw new IllegalArgumentException("Request was not well informed.");
		}
		return categoryService.listByLanguage(languageCode).stream().map(categoryMapper::toDTO).toList();
	}

	@GetMapping("/{id}")
	public ResponseEntity<CategoryDTO> findById(@PathVariable @NotNull @Positive Long id) {
		CategoryDTO category = categoryService.findById(id).map(categoryMapper::toDTO)
				.orElseThrow(() -> new EntityNotFoundException("Category not found with ID: " + id));
		return ResponseEntity.ok(category);
	}

}
