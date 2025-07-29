package com.whereslist.api.category.control;

import com.whereslist.api.category.boundary.CategoryResponseDTO;
import com.whereslist.api.category.entity.Category;
import org.springframework.stereotype.Component;

@Component
public class CategoryResponseMapper {

	public CategoryResponseDTO toDTO(Category category) {

		if (category == null) {
			return null;
		}

		return new CategoryResponseDTO(category.getId(), category.getName());
	}

}
