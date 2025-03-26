package com.whereslist.api.category.boundary;

import com.whereslist.api.category.entity.Category;

import java.util.List;

public interface CategoryService {

    List<CategoryResponseDTO> list();

    List<CategoryResponseDTO> listByLanguage();

    List<CategoryResponseDTO> listByDivisionAndLanguage(Long divisionId);

    Category findById(Long id);
}
