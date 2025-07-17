package com.whereslist.api.nationality.domain.repository;

import com.whereslist.api.nationality.domain.entity.Nationality;

import java.util.List;
import java.util.Optional;

public interface NationalityRepository {

    List<Nationality> list();

    List<Nationality> listByLanguageCode(String languageCode);

    Optional<Nationality> findById(Long id);
}
