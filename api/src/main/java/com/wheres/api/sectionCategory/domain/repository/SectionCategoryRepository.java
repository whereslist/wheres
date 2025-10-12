package com.wheres.api.sectionCategory.domain.repository;

import com.wheres.api.sectionCategory.domain.entity.SectionCategory;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SectionCategoryRepository {

    List<SectionCategory> list();

    List<SectionCategory> listByLanguageCode(String languageCode);

    Optional<SectionCategory> findById(UUID id);
}
