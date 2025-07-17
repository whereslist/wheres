package com.whereslist.api.search.domain.repository;

import com.whereslist.api.person.entity.Person;

public interface PersonSearchRepository {
    void save(Person person);
}
