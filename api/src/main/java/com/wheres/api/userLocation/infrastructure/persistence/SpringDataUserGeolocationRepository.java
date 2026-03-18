package com.wheres.api.userLocation.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface SpringDataUserGeolocationRepository extends JpaRepository<UserGeolocationEntity, Long> {

    Optional<UserGeolocationEntity> findByAccountId(UUID accountId);
}
