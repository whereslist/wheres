package com.whereslist.api.categoryDivision.control;

import com.whereslist.api.categoryDivision.boundary.CategoryDivisionResponseDTO;
import com.whereslist.api.categoryDivision.entity.CategoryDivision;
import org.springframework.stereotype.Component;

@Component
public class CategoryDivisionResponseMapper {

    public CategoryDivisionResponseDTO toDTO(CategoryDivision categoryDivision) {

        if (categoryDivision == null) {
            return null;
        }

        return new CategoryDivisionResponseDTO(categoryDivision.getId(), categoryDivision.getName());
    }

}
