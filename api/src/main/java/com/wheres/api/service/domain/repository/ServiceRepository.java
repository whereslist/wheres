package com.wheres.api.service.domain.repository;
import com.wheres.api.service.application.dto.ServiceListingFilter;
import com.wheres.api.service.domain.entity.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public interface ServiceRepository {
    Service save(Service service);
    Optional<Service> findBySlug(String slug);
    Page<Service> findListedByOwnerAliasName(String ownerAliasName, Pageable pageable);
    Page<Service> findListedByOwnerAliasName(String ownerAliasName, Pageable pageable, ServiceListingFilter filter);
    Page<Service> findByOwnerAccountId(UUID ownerAccountId, Pageable pageable);
    Page<Service> findAllActive(Pageable pageable);
    Page<Service> findAllActiveByQuery(String query, Pageable pageable);
    List<Service> findAll();

    List<Service> findActiveListedByOwnerAliasNameIn(Set<String> aliasNames, int limit);
    /** Returns the unsigned storage path of the first photo for the given service slug. */
    Optional<String> findPhotoUrlBySlug(String slug);

    /** Lightweight projection: title + first photo URL for multiple slugs (for feed). */
    Map<String, String[]> findTitleAndPhotoBySlugIn(Collection<String> slugs);

    /** Returns all services linked to a given ownerAlias (for review aggregation). */
    List<Service> findAllByOwnerAliasName(String ownerAliasName);

    void delete(Service service);
}
