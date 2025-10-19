package com.wheres.api.locality.domain.repository;

import com.wheres.api.locality.domain.entity.Locality;

import java.util.Optional;

public interface LocalityRepository {

    Optional<Locality> findById(Long id);

}
