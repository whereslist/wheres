package com.wheres.api.community.infrastructure.persistence;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SpringDataCommunityRepository extends JpaRepository<CommunityEntity, UUID> {

    @EntityGraph(attributePaths = {"aliasEntity"})
    Optional<CommunityEntity> findByAliasEntity_AliasName(String aliasName);

    @EntityGraph(attributePaths = {"aliasEntity"})
    List<CommunityEntity> findByOwnerAccountIdOrderByCreatedAtDesc(UUID ownerAccountId);

    @Query("select c.profile.photoUrl from CommunityEntity c where c.aliasEntity.aliasName = :aliasName")
    Optional<String> findPhotoUrlByAliasName(String aliasName);

    @Query("select c.aliasEntity.aliasName from CommunityEntity c where c.id = :id")
    Optional<String> findAliasNameById(UUID id);
}
