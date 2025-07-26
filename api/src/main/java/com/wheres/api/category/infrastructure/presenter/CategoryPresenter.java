package com.wheres.api.category.infrastructure.presenter;

import com.wheres.api.category.application.dto.CategoryDTO;
import com.wheres.api.category.domain.entity.Category;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class CategoryPresenter {

    public CategoryDTO toDTO(Category category) {
        if (category == null) {
            return null;
        }
        return new CategoryDTO(
                category.getId(),
                category.getName()
        );
    }

    public List<CategoryDTO> toDTO(List<Category> categories) {
        if (categories == null || categories.isEmpty()) {
            return List.of();
        }
        return categories.stream()
                .map(this::toDTO)
                .toList();
    }
}
