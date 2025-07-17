package com.whereslist.api.sectionCategory.domain.repository;

import com.whereslist.api.sectionCategory.domain.entity.SectionCategory;

import java.util.List;
import java.util.Optional;

public interface SectionCategoryRepository {

    List<SectionCategory> list();

    List<SectionCategory> listByLanguageCode(String languageCode);

    Optional<SectionCategory> findById(Long id);
}
