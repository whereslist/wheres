package com.whereslist.api.categorySection.control;

import com.whereslist.api.categorySection.boundary.CategorySectionResponseDTO;
import com.whereslist.api.categorySection.entity.CategorySection;
import org.springframework.stereotype.Component;

@Component
public class CategorySectionResponseMapper {

    public CategorySectionResponseDTO toDTO(CategorySection categorySection) {

        if (categorySection == null) {
            return null;
        }

        return new CategorySectionResponseDTO(categorySection.getId(), categorySection.getName());
    }

}
