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

}
