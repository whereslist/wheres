package com.wheres.api.personDocument.infrastructure.persistence;

import com.wheres.api.person.domain.entity.Person;
import com.wheres.api.personDocument.domain.repository.PersonDocumentRepository;
import com.wheres.api.personDocument.infrastructure.mapper.PersonDocumentMapper;
import org.springframework.stereotype.Repository;

@Repository
public class ElasticsearchPersonDocumentRepository implements PersonDocumentRepository {

    private final SpringDataElasticsearchPersonDocumentRepository springDataElasticsearchPersonDocumentRepository;
    private final PersonDocumentMapper personDocumentMapper;

    public ElasticsearchPersonDocumentRepository(SpringDataElasticsearchPersonDocumentRepository springDataElasticsearchPersonDocumentRepository,
                                                 PersonDocumentMapper personDocumentMapper) {
        this.springDataElasticsearchPersonDocumentRepository = springDataElasticsearchPersonDocumentRepository;
        this.personDocumentMapper = personDocumentMapper;
    }


    @Override
    public void save(Person person) {
        springDataElasticsearchPersonDocumentRepository.save(personDocumentMapper.toDocument(person));
    }

    @Override
    public void saveAll(Iterable<Person> people){
        springDataElasticsearchPersonDocumentRepository.saveAll(personDocumentMapper.toDocument(people));
    }
}
