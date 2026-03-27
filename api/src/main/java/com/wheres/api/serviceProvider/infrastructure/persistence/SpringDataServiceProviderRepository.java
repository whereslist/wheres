package com.wheres.api.serviceProvider.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SpringDataServiceProviderRepository extends JpaRepository<ServiceProviderEntity, UUID> {

    @Query("SELECT p FROM ServiceProviderEntity p JOIN p.aliasEntity a WHERE a.aliasName = :aliasName")
    Optional<ServiceProviderEntity> findByAliasName(String aliasName);

    Optional<ServiceProviderEntity> findByOwnerAccountId(UUID ownerAccountId);

    boolean existsByOwnerAccountId(UUID ownerAccountId);

    @Query("SELECT COUNT(p) > 0 FROM ServiceProviderEntity p JOIN p.aliasEntity a WHERE a.aliasName = :aliasName")
    boolean existsByAliasName(String aliasName);

    @Query("SELECT p.profile.photoUrl FROM ServiceProviderEntity p JOIN p.aliasEntity a WHERE a.aliasName = :aliasName")
    Optional<String> findPhotoUrlByAliasName(String aliasName);
}
