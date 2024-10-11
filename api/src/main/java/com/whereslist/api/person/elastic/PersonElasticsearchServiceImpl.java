package com.whereslist.api.person.elastic;

import com.whereslist.api.person.Person;
import com.whereslist.api.person.PersonRequestMapper;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
public class PersonElasticsearchServiceImpl implements PersonElasticsearchService {

    private final PersonElasticsearchRepository personElasticsearchRepository;
    private final PersonRequestMapper personRequestMapper;

    public PersonElasticsearchServiceImpl(PersonElasticsearchRepository personElasticsearchRepository,
                                          PersonRequestMapper personRequestMapper) {
        this.personElasticsearchRepository = personElasticsearchRepository;
        this.personRequestMapper = personRequestMapper;
    }

    @Override
    public void savePerson(Person person) {
        personElasticsearchRepository.save(personRequestMapper.toPersonDocument(person));
    }
}
