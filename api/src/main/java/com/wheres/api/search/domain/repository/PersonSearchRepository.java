package com.wheres.api.search.domain.repository;

import com.wheres.api.person.entity.Person;

public interface PersonSearchRepository {
    void save(Person person);
}
