package com.wheres.api.person.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;
import java.util.UUID;

public interface SpringDataPersonRepository extends JpaRepository<PersonEntity, Long> {
    @Query("SELECT p FROM PersonEntity p "
           + "JOIN FETCH p.aliasEntity a "
           + "WHERE a.aliasName = :aliasName")
    Optional<PersonEntity> findByAliasName(String aliasName);

    @Query("SELECT p FROM PersonEntity p "
           + "JOIN FETCH p.accountEntity a "
           + "WHERE a.id = :accountId")
    Optional<PersonEntity> findByAccountId(UUID accountId);
}
