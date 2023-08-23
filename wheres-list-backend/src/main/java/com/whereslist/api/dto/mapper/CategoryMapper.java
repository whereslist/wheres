package com.whereslist.api.dto.mapper;

import org.springframework.stereotype.Component;

import com.whereslist.api.dto.CategoryDTO;
import com.whereslist.api.model.Category;

@Component
public class CategoryMapper {

	public CategoryDTO toDTO(Category category) {

		if (category == null) {
			return null;
		}

		return new CategoryDTO(category.getId(), category.getName());
	}

	public Category toCategory(CategoryDTO categoryDTO) {
		if (categoryDTO == null) {
			return null;
		}
		Category category = new Category();
		if (categoryDTO.id() != null) {
			category.setId(categoryDTO.id());
		}
		if (categoryDTO.name() != null) {
			category.setName(categoryDTO.name());
		}
		return category;
	}

}
