package com.wheres.api.person.application.usecase;

import com.wheres.api.account.application.usecase.GetCurrentAccountUseCase;
import com.wheres.api.person.domain.repository.PersonRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

@Service
public class UpdatePersonNameUseCase {

    private final PersonRepository personRepository;
    private final GetCurrentAccountUseCase getCurrentAccountUseCase;
    //private final PersonSearchRepository personSearchRepository;

    public UpdatePersonNameUseCase(PersonRepository personRepository,
                                   GetCurrentAccountUseCase getCurrentAccountUseCase) {
        this.personRepository = personRepository;
        this.getCurrentAccountUseCase = getCurrentAccountUseCase;
        //this.personSearchRepository = personSearchRepository;
    }

    @Transactional
    public void execute(String newName) {
        var account = getCurrentAccountUseCase.execute();
        var person = account.getPerson();
        person.setName(newName);
        var personUpdated = personRepository.save(person);
        //personSearchRepository.savePerson(personUpdated);
    }
}