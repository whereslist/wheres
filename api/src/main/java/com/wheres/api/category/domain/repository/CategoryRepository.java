package com.wheres.api.category.domain.repository;

import com.wheres.api.category.domain.entity.Category;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository {

    List<Category> list();

    List<Category> listBySectionId(Long sectionId);

    List<Category> listByLanguageCode(String languageCode);

    List<Category> listBySectionIdAndLanguageCode(Long sectionId, String languageCode);

    List<Category> searchByName(String name);

    List<Category> searchByNameAndLanguageCode(String name, String languageCode);

    Optional<Category> findById(Long id);
}
