package com.wheres.api.search.domain.repository;

import com.wheres.api.person.infrastructure.persistence.PersonEntity;

public interface PersonSearchRepository {
    void save(PersonEntity personEntity);
}
