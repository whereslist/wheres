package com.whereslist.api.person.elastic;

import com.whereslist.api.person.Person;
import com.whereslist.api.person.PersonRequestMapper;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
public class PersonElasticsearchServiceImpl implements PersonElasticsearchService {

    private final PersonElastichsearchRepository personElastichsearchRepository;
    private final PersonRequestMapper personRequestMapper;

    public PersonElasticsearchServiceImpl(PersonElastichsearchRepository repository, PersonRequestMapper mapper) {
        this.personElastichsearchRepository = repository;
        this.personRequestMapper = mapper;
    }

    @Override
    public void savePerson(Person person) {
        personElastichsearchRepository.save(personRequestMapper.toPersonDocument(person));
    }
}
