package com.wheres.api.neighborhood.domain.repository;

import com.wheres.api.neighborhood.domain.entity.Neighborhood;

import java.util.List;
import java.util.Optional;

public interface NeighborhoodRepository {

    List<Neighborhood> list();

    List<Neighborhood> listByLanguageCode(String languageCode);

    Optional<Neighborhood> findById(Long id);
}
