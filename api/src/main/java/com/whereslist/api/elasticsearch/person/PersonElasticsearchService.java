package com.whereslist.api.elasticsearch.person;

import com.whereslist.api.person.entity.Person;

public interface PersonElasticsearchService {
    void savePerson(Person person);
}
