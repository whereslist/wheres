package com.wheres.api.locality.domain.repository;

import com.wheres.api.locality.domain.entity.Locality;

import java.util.List;
import java.util.Optional;

public interface LocalityRepository {

    Optional<Locality> findById(Long id);

    List<Locality> listByCity(Long cityId);

    List<Locality> listByCityIdAndLanguageCode(Long cityId, String languageCode);

}
