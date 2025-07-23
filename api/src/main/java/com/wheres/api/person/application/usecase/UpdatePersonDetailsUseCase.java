package com.wheres.api.person.application.usecase;

import com.wheres.api.account.application.usecase.GetCurrentAccountUseCase;
import com.wheres.api.authentication.application.usecase.RefreshUserDetailsInAllSessionsUseCase;
import com.wheres.api.person.application.dto.UpdatePersonDetailsRequestDTO;
import com.wheres.api.person.domain.repository.PersonRepository;
import org.springframework.stereotype.Service;

@Service
public class UpdatePersonDetailsUseCase {

    private final PersonRepository personRepository;
    private final GetCurrentAccountUseCase getCurrentAccountUseCase;
    private final RefreshUserDetailsInAllSessionsUseCase refreshUserDetailsInAllSessionsUseCase;

    public UpdatePersonDetailsUseCase(PersonRepository personRepository,
                                      GetCurrentAccountUseCase getCurrentAccountUseCase,
                                      RefreshUserDetailsInAllSessionsUseCase refreshUserDetailsInAllSessionsUseCase) {
        this.personRepository = personRepository;
        this.getCurrentAccountUseCase = getCurrentAccountUseCase;
        this.refreshUserDetailsInAllSessionsUseCase = refreshUserDetailsInAllSessionsUseCase;
    }

    public void execute(UpdatePersonDetailsRequestDTO dto) {
        var account = getCurrentAccountUseCase.execute();
        var person = account.getPerson();

        if (dto.name() != null) {
            person.setName(dto.name());
        }

        if (dto.description() != null) {
            person.setDescription(dto.description());
        }

        if (dto.aliasName() != null) {
            person.setAliasName(dto.aliasName());
        }

        personRepository.save(person);
        refreshUserDetailsInAllSessionsUseCase.execute(account.getUsername());
    }

}
