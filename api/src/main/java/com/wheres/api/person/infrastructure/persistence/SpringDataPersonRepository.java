package com.wheres.api.person.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SpringDataPersonRepository extends JpaRepository<PersonEntity, UUID> {
    @Query("SELECT p FROM PersonEntity p "
           + "JOIN FETCH p.aliasEntity a "
           + "WHERE a.aliasName = :aliasName")
    Optional<PersonEntity> findByAliasName(String aliasName);

    @Query("SELECT p FROM PersonEntity p "
           + "JOIN p.accountEntity a "
           + "WHERE a.id = :accountId")
    Optional<PersonEntity> findByAccountId(UUID accountId);

    @Query("SELECT p.id FROM PersonEntity p "
           + "JOIN p.aliasEntity a "
           + "WHERE a.aliasName = :aliasName")
    Optional<UUID> findIdByAliasEntity_AliasName(@Param("aliasName") String aliasName);

    @Query("SELECT p FROM PersonEntity p "
           + "JOIN FETCH p.aliasEntity a "
           + "WHERE a.aliasName IN :aliasNames")
    List<PersonEntity> findAllByAliasNameIn(@Param("aliasNames") Collection<String> aliasNames);

    @Query("SELECT p FROM PersonEntity p "
           + "JOIN FETCH p.aliasEntity a "
           + "JOIN p.accountEntity acc "
           + "WHERE acc.id IN :accountIds")
    List<PersonEntity> findAllByAccountIdIn(@Param("accountIds") Collection<UUID> accountIds);

    @Query("SELECT p.aliasEntity.aliasName FROM PersonEntity p WHERE p.id = :id")
    Optional<String> findAliasNameById(@Param("id") UUID id);

    @Query("SELECT p.profile.photoUrl FROM PersonEntity p JOIN p.aliasEntity a WHERE a.aliasName = :aliasName")
    Optional<String> findPhotoUrlByAliasName(@Param("aliasName") String aliasName);

    @Query("SELECT a.aliasName, p.profile.photoUrl FROM PersonEntity p JOIN p.aliasEntity a WHERE a.aliasName IN :aliasNames")
    List<Object[]> findPhotoUrlsByAliasNameIn(@Param("aliasNames") Collection<String> aliasNames);
}
