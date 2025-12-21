package com.wheres.api.person.domain.repository;

import com.wheres.api.person.domain.entity.Person;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PersonRepository {

    Optional<Person> findById(UUID id);

    Optional<Person> findByAliasName(String aliasName);

    Optional<Person> findByAccountId(UUID accountId);

    Optional<UUID> findIdByAliasName(String aliasName);

    List<Person> findAll();

    Person save(Person person);
}
