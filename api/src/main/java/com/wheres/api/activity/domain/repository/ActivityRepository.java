package com.wheres.api.activity.domain.repository;

import com.wheres.api.activity.domain.entity.Activity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public interface ActivityRepository {

    Activity save(Activity activity);

    Optional<Activity> findBySlug(String slug);

    Optional<UUID> findIdBySlug(String slug);

    Page<Activity> findByOwnerAccountId(UUID ownerAccountId, Pageable pageable);

    Page<Activity> findByPlaceAliasName(String placeAliasName, Pageable pageable);

    Page<Activity> findByOwnerAliasName(String ownerAliasName, Pageable pageable);

    List<Activity> findActiveByOwnerAliasNameIn(Set<String> aliasNames, int limit);

    List<Activity> findAll();

    void delete(Activity activity);
}
