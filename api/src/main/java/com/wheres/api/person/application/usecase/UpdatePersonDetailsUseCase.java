package com.wheres.api.person.application.usecase;

import com.wheres.api.account.application.usecase.GetCurrentAccountUseCase;
import com.wheres.api.alias.application.usecase.ValidateAliasUniquenessUseCase;
import com.wheres.api.authentication.application.usecase.RefreshUserDetailsInAllSessionsUseCase;
import com.wheres.api.person.application.dto.UpdatePersonDetailsRequestDTO;
import com.wheres.api.person.domain.repository.PersonRepository;
import org.springframework.stereotype.Service;

@Service
public class UpdatePersonDetailsUseCase {

    private final PersonRepository personRepository;
    private final GetCurrentAccountUseCase getCurrentAccountUseCase;
    private final ValidateAliasUniquenessUseCase validateAliasUniquenessUseCase;
    private final RefreshUserDetailsInAllSessionsUseCase refreshUserDetailsInAllSessionsUseCase;

    public UpdatePersonDetailsUseCase(PersonRepository personRepository,
                                      GetCurrentAccountUseCase getCurrentAccountUseCase,
                                      ValidateAliasUniquenessUseCase validateAliasUniquenessUseCase,
                                      RefreshUserDetailsInAllSessionsUseCase refreshUserDetailsInAllSessionsUseCase) {
        this.personRepository = personRepository;
        this.getCurrentAccountUseCase = getCurrentAccountUseCase;
        this.validateAliasUniquenessUseCase = validateAliasUniquenessUseCase;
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

        if (dto.aliasName() != null && !dto.aliasName().equals(person.getAlias().getAliasName())) {
            validateAliasUniquenessUseCase.execute(dto.aliasName());
            person.setAliasName(dto.aliasName());
        }

        personRepository.save(person);
        refreshUserDetailsInAllSessionsUseCase.execute(account.getUsername());
    }

}
