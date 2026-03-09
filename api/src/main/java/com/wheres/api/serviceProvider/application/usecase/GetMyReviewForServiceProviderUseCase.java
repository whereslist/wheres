package com.wheres.api.serviceProvider.application.usecase;

import com.wheres.api.account.application.usecase.GetCurrentAccountUseCase;
import com.wheres.api.serviceProvider.domain.repository.ServiceProviderRepository;
import com.wheres.api.review.domain.entity.Review;
import com.wheres.api.shared.exception.RecordNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
public class GetMyReviewForServiceProviderUseCase {

    private final GetCurrentAccountUseCase getCurrentAccountUseCase;
    private final ServiceProviderRepository professionalRepository;

    public GetMyReviewForServiceProviderUseCase(GetCurrentAccountUseCase getCurrentAccountUseCase,
                                              ServiceProviderRepository professionalRepository) {
        this.getCurrentAccountUseCase = getCurrentAccountUseCase;
        this.professionalRepository = professionalRepository;
    }

    @Transactional(readOnly = true)
    public Review execute(String aliasName) {
        var professional = professionalRepository.findByAliasName(aliasName)
                .orElseThrow(() -> new RecordNotFoundException(aliasName));

        var currentUser = getCurrentAccountUseCase.execute();
        var person = currentUser.getPerson();

        return professional.findReviewByPerson(person).orElse(null);
    }
}
