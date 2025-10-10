package com.wheres.api.person.domain.repository;

import com.wheres.api.person.domain.entity.Person;

import java.util.List;
import java.util.Optional;

public interface PersonRepository {

    Optional<Person> findById(Long id);

    Optional<Person> findByAliasName(String aliasName);

    Optional<Person> findByAccountId(Long accountId);

    List<Person> findAll();

    Person save(Person person);
}
