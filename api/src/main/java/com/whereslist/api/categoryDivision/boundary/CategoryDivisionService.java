package com.whereslist.api.categoryDivision.boundary;

import com.whereslist.api.categoryDivision.entity.CategoryDivision;
import com.whereslist.api.categorySection.entity.CategorySection;

import java.util.List;

public interface CategoryDivisionService {

    List<CategoryDivisionResponseDTO> list();

    List<CategoryDivisionResponseDTO> listByLanguage();

    List<CategoryDivisionResponseDTO> listByCategorySectionAndLanguage(Long sectionId);

    CategoryDivision findById(Long id);
}
