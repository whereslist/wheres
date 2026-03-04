package com.wheres.api.person.domain.repository;

import com.wheres.api.person.domain.entity.Person;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PersonRepository {

    Optional<Person> findById(UUID id);

    Optional<Person> findByAliasName(String aliasName);

    Optional<Person> findByAccountId(UUID accountId);

    Optional<UUID> findIdByAliasName(String aliasName);

    List<Person> findAll();

    List<Person> findAllByAliasNameIn(Collection<String> aliasNames);

    /** Batch-load persons by their linked account IDs (used to resolve confirmed event attendees). */
    List<Person> findAllByAccountIdIn(Collection<UUID> accountIds);

    Optional<String> findAliasNameById(UUID id);

    Optional<String> findPhotoUrlByAliasName(String aliasName);

    /** Batch-resolve photo URLs for multiple alias names in a single query. */
    java.util.Map<String, String> findPhotoUrlsByAliasNameIn(Collection<String> aliasNames);

    Person save(Person person);
}
