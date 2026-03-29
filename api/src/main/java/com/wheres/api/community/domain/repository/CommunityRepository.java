package com.wheres.api.community.domain.repository;

import com.wheres.api.community.domain.entity.Community;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CommunityRepository {

    Community save(Community community);

    Optional<Community> findById(UUID id);

    Optional<Community> findByAliasName(String aliasName);

    List<Community> findByOwnerAccountId(UUID ownerAccountId);

    Optional<String> findPhotoUrlByAliasName(String aliasName);

    Optional<String> findAliasNameById(UUID id);
}
