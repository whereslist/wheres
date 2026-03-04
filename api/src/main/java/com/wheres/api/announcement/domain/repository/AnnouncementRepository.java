package com.wheres.api.announcement.domain.repository;

import com.wheres.api.announcement.domain.entity.Announcement;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public interface AnnouncementRepository {

    Announcement save(Announcement announcement);

    Optional<Announcement> findBySlug(String slug);

    Page<Announcement> findListedByOwnerAliasName(String ownerAliasName, Pageable pageable);

    Page<Announcement> findByOwnerAccountId(UUID ownerAccountId, Pageable pageable);

    Page<Announcement> findAllActive(Pageable pageable);

    Page<Announcement> findAllActiveByQuery(String query, Pageable pageable);

    List<Announcement> findAll();

    List<Announcement> findActiveListedByOwnerAliasNameIn(Set<String> aliasNames, int limit);

    void delete(Announcement announcement);
}
