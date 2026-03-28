package com.wheres.api.shared.feature.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

public interface AvailabilityRuleRepository extends JpaRepository<AvailabilityRuleEntity, UUID> {

    List<AvailabilityRuleEntity> findByOwnerIdAndOwnerType(UUID ownerId, String ownerType);

    @Modifying
    @Transactional
    void deleteByOwnerIdAndOwnerType(UUID ownerId, String ownerType);
}
