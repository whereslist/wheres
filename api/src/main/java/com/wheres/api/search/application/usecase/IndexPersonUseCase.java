package com.wheres.api.search.application.usecase;

import com.wheres.api.person.domain.entity.Person;
import com.wheres.api.search.domain.repository.PersonSearchRepository;
import org.springframework.stereotype.Service;

@Service
public class IndexPersonUseCase {

    private final PersonSearchRepository personSearchRepository;

    public IndexPersonUseCase(PersonSearchRepository personSearchRepository) {
        this.personSearchRepository = personSearchRepository;
    }

    public void execute(Person person) {
        personSearchRepository.save(person);
    }
}
