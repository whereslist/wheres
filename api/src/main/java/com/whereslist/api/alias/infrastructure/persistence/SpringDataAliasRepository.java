package com.whereslist.api.alias.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SpringDataAliasRepository extends JpaRepository<AliasEntity, Long> {
    @Query(
            "SELECT a FROM AliasEntity a "
                    + "WHERE a.aliasName = :aliasName"
    )
    Optional<AliasEntity> findByAliasName(@Param("aliasName") String aliasName);
}
