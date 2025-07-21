package com.wheres.api.person.application.usecase;

import com.wheres.api.account.application.usecase.GetCurrentAccountUseCase;
import com.wheres.api.person.domain.repository.PersonRepository;
import org.springframework.stereotype.Service;

@Service
public class UpdatePersonDescriptionUseCase {
    private final PersonRepository personRepository;
    private final GetCurrentAccountUseCase getCurrentAccountUseCase;

    public UpdatePersonDescriptionUseCase(PersonRepository personRepository,
                                          GetCurrentAccountUseCase getCurrentAccountUseCase) {
        this.personRepository = personRepository;
        this.getCurrentAccountUseCase = getCurrentAccountUseCase;
    }

    public void execute(String description) {
        var account = getCurrentAccountUseCase.execute();
        var person = account.getPerson();
        person.setDescription(description);
        personRepository.save(person);
    }
}
