package com.wheres.api.search.domain.repository;

import com.wheres.api.person.domain.entity.Person;

public interface PersonSearchRepository {

    void save(Person person);

    void saveAll(Iterable<Person> people);
}
