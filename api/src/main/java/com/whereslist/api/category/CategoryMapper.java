package com.whereslist.api.category;

import com.whereslist.api.category.entity.Category;
import org.springframework.stereotype.Component;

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
