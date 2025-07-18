package com.wheres.api.alias.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface SpringDataAliasRepository extends JpaRepository<AliasEntity, Long> {
    @Query(
            "SELECT a FROM AliasEntity a "
                    + "WHERE a.aliasName = :aliasName"
    )
    Optional<AliasEntity> findByAliasName(@Param("aliasName") String aliasName);
}
