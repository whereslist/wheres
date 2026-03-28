package com.wheres.api.shared.feature.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface AvailabilityOverrideRepository extends JpaRepository<AvailabilityOverrideEntity, UUID> {

    List<AvailabilityOverrideEntity> findByOwnerIdAndOwnerType(UUID ownerId, String ownerType);

    List<AvailabilityOverrideEntity> findByOwnerIdAndOwnerTypeAndDateGreaterThanEqual(
            UUID ownerId, String ownerType, LocalDate fromDate);

    void deleteByOwnerIdAndOwnerType(UUID ownerId, String ownerType);
}
