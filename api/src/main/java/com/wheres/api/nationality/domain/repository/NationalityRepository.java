package com.wheres.api.nationality.domain.repository;

import com.wheres.api.nationality.domain.entity.Nationality;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface NationalityRepository {

    List<Nationality> list();

    List<Nationality> listByLanguageCode(String languageCode);

    Optional<Nationality> findById(UUID id);
}
