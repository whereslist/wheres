package com.wheres.api.service.domain.repository;

import com.wheres.api.service.domain.entity.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public interface ServiceRepository {
    Service save(Service service);
    Optional<Service> findBySlug(String slug);
    Page<Service> findListedByOwnerAliasName(String ownerAliasName, Pageable pageable);
    Page<Service> findByOwnerAccountId(UUID ownerAccountId, Pageable pageable);
    Page<Service> findAllActive(Pageable pageable);
    Page<Service> findAllActiveByQuery(String query, Pageable pageable);
    List<Service> findAll();

    List<Service> findActiveListedByOwnerAliasNameIn(Set<String> aliasNames, int limit);

    void delete(Service service);
}
