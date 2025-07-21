package com.wheres.api.person.application.usecase;

import com.wheres.api.account.application.usecase.GetCurrentAccountUseCase;
import com.wheres.api.person.domain.repository.PersonRepository;
import org.springframework.stereotype.Service;

@Service
public class UpdatePersonAliasUseCase {
    private final PersonRepository personRepository;
    private final GetCurrentAccountUseCase getCurrentAccountUseCase;

    public UpdatePersonAliasUseCase(PersonRepository personRepository,
                                    GetCurrentAccountUseCase getCurrentAccountUseCase) {
        this.personRepository = personRepository;
        this.getCurrentAccountUseCase = getCurrentAccountUseCase;
    }

    public void execute(String aliasName) {
        var account = getCurrentAccountUseCase.execute();
        var person = account.getPerson();
        person.setAliasName(aliasName);
        personRepository.save(person);
    }
}
