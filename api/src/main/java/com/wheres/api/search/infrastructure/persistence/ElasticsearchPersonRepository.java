package com.wheres.api.search.infrastructure.persistence;

import com.wheres.api.person.domain.entity.Person;
import com.wheres.api.person.infrastructure.persistence.PersonEntity;
import com.wheres.api.search.domain.repository.PersonSearchRepository;
import com.wheres.api.search.infrastructure.mapper.PersonDocumentMapper;
import org.springframework.stereotype.Repository;

@Repository
public class ElasticsearchPersonRepository implements PersonSearchRepository {

    private final SpringDataElasticsearchPersonRepository springDataElasticsearchPersonRepository;
    private final PersonDocumentMapper personDocumentMapper;

    public ElasticsearchPersonRepository(SpringDataElasticsearchPersonRepository springDataElasticsearchPersonRepository,
                                         PersonDocumentMapper personDocumentMapper) {
        this.springDataElasticsearchPersonRepository = springDataElasticsearchPersonRepository;
        this.personDocumentMapper = personDocumentMapper;
    }


    @Override
    public void save(Person person) {
        springDataElasticsearchPersonRepository.save(personDocumentMapper.toDocument(person));
    }

    @Override
    public void saveAll(Iterable<Person> people){
        springDataElasticsearchPersonRepository.saveAll(personDocumentMapper.toDocument(people));
    }
}
