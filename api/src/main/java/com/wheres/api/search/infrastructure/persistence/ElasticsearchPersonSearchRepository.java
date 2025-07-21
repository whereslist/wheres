package com.wheres.api.search.infrastructure.persistence;

import com.wheres.api.person.infrastructure.mapper.PersonRequestMapper;
import com.wheres.api.person.infrastructure.persistence.PersonEntity;
import com.wheres.api.search.domain.repository.PersonSearchRepository;

public class ElasticsearchPersonSearchRepository implements PersonSearchRepository {

    private final SpringDataPersonSearchRepository springDataPersonSearchRepository;
    private final PersonRequestMapper personRequestMapper;

    public ElasticsearchPersonSearchRepository(SpringDataPersonSearchRepository springDataPersonSearchRepository,
                                               PersonRequestMapper personRequestMapper) {
        this.springDataPersonSearchRepository = springDataPersonSearchRepository;
        this.personRequestMapper = personRequestMapper;
    }

    @Override
    public void save(PersonEntity personEntity) {
        springDataPersonSearchRepository.save(personRequestMapper.toPersonDocument(personEntity));
    }
}
