package com.wheres.api.person.domain.repository;

import com.wheres.api.person.domain.entity.Person;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PersonRepository {

    Optional<Person> findById(Long id);

    Optional<Person> findByAliasName(String aliasName);

    Optional<Person> findByAccountId(UUID accountId);

    List<Person> findAll();

    Person save(Person person);
}
