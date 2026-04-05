package com.wheres.api.profileLinkPage.infrastructure.persistence;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;
import java.util.UUID;

public interface SpringDataProfileLinkPageRepository extends JpaRepository<ProfileLinkPageEntity, UUID> {

    @EntityGraph(attributePaths = {"aliasEntity", "items"})
    @Query("SELECT p FROM ProfileLinkPageEntity p JOIN p.aliasEntity a WHERE a.aliasName = :aliasName")
    Optional<ProfileLinkPageEntity> findByAliasName(String aliasName);

    @EntityGraph(attributePaths = {"aliasEntity", "items"})
    Optional<ProfileLinkPageEntity> findByAliasEntity_Id(UUID aliasId);
}
