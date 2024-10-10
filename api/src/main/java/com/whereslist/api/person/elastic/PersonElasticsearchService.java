package com.whereslist.api.person.elastic;

import com.whereslist.api.person.Person;

public interface PersonElasticsearchService {
    void savePerson(Person person);
}
