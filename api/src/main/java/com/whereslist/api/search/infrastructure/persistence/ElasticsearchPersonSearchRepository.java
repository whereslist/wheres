package com.whereslist.api.search.infrastructure.persistence;

import com.whereslist.api.person.control.PersonRequestMapper;
import com.whereslist.api.person.entity.Person;
import com.whereslist.api.search.domain.repository.PersonSearchRepository;
import org.springframework.stereotype.Repository;

@Repository
public class ElasticsearchPersonSearchRepository implements PersonSearchRepository {

    private final SpringDataPersonSearchRepository springDataPersonSearchRepository;
    private final PersonRequestMapper personRequestMapper;

    public ElasticsearchPersonSearchRepository(SpringDataPersonSearchRepository springDataPersonSearchRepository,
                                               PersonRequestMapper personRequestMapper) {
        this.springDataPersonSearchRepository = springDataPersonSearchRepository;
        this.personRequestMapper = personRequestMapper;
    }

    @Override
    public void save(Person person) {
        springDataPersonSearchRepository.save(personRequestMapper.toPersonDocument(person));
    }
}
