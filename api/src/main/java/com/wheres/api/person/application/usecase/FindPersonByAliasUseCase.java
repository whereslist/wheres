package com.wheres.api.person.application.usecase;

import com.wheres.api.person.domain.entity.Person;
import com.wheres.api.person.domain.repository.PersonRepository;
import com.wheres.api.shared.exception.RecordNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class FindPersonByAliasUseCase {
    private final PersonRepository personRepository;

    public FindPersonByAliasUseCase(PersonRepository personRepository) {
        this.personRepository = personRepository;
    }

    public Person execute(String aliasName) {
        return personRepository.findByAliasName(aliasName)
                .orElseThrow(() -> new RecordNotFoundException(aliasName));
    }
}