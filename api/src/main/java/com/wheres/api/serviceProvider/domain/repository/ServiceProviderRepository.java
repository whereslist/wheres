package com.wheres.api.serviceProvider.domain.repository;

import com.wheres.api.serviceProvider.domain.entity.ServiceProvider;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ServiceProviderRepository {

    ServiceProvider save(ServiceProvider profile);

    Optional<ServiceProvider> findById(UUID id);

    Optional<ServiceProvider> findByAliasName(String aliasName);

    Optional<ServiceProvider> findByOwnerAccountId(UUID ownerAccountId);

    boolean existsByOwnerAccountId(UUID ownerAccountId);

    List<ServiceProvider> findAll();

    void delete(ServiceProvider profile);

    Optional<String> findPhotoUrlByAliasName(String aliasName);
}
