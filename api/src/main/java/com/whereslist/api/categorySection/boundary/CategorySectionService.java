package com.whereslist.api.categorySection.boundary;

import com.whereslist.api.categorySection.entity.CategorySection;

import java.util.List;

public interface CategorySectionService {

    List<CategorySectionResponseDTO> list();

    List<CategorySectionResponseDTO> listByLanguage();

    CategorySection findById(Long id);
}
