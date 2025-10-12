package com.wheres.api.category.domain.repository;

import com.wheres.api.category.domain.entity.Category;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CategoryRepository {

    List<Category> list();

    List<Category> listBySectionId(UUID sectionId);

    List<Category> listByLanguageCode(String languageCode);

    List<Category> listBySectionIdAndLanguageCode(UUID sectionId, String languageCode);

    List<Category> searchByName(String name);

    List<Category> searchByNameAndLanguageCode(String name, String languageCode);

    Optional<Category> findById(UUID id);
}
