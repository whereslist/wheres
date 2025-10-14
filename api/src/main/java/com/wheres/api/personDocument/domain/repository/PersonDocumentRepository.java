package com.wheres.api.personDocument.domain.repository;

import com.wheres.api.person.domain.entity.Person;

public interface PersonDocumentRepository {

    void save(Person person);

    void saveAll(Iterable<Person> people);
}
