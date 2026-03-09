package com.wheres.api.serviceProvider.application.usecase;

import com.wheres.api.account.application.usecase.GetCurrentAccountUseCase;
import com.wheres.api.serviceProvider.domain.repository.ServiceProviderRepository;
import com.wheres.api.review.domain.entity.Review;
import com.wheres.api.shared.exception.ElementNotFoundException;
import com.wheres.api.shared.exception.RecordNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
public class DeleteServiceProviderReviewUseCase {

    private final ServiceProviderRepository professionalRepository;
    private final GetCurrentAccountUseCase getCurrentAccountUseCase;

    public DeleteServiceProviderReviewUseCase(ServiceProviderRepository professionalRepository,
                                            GetCurrentAccountUseCase getCurrentAccountUseCase) {
        this.professionalRepository = professionalRepository;
        this.getCurrentAccountUseCase = getCurrentAccountUseCase;
    }

    @Transactional
    public void execute(String aliasName) {
        var professional = professionalRepository.findByAliasName(aliasName)
                .orElseThrow(() -> new RecordNotFoundException(aliasName));

        var currentUser = getCurrentAccountUseCase.execute();
        var person = currentUser.getPerson();

        Review reviewToRemove = professional.findReviewByPerson(person)
                .orElseThrow(() -> new ElementNotFoundException("Review"));

        professional.removeReview(reviewToRemove);
        professionalRepository.save(professional);
    }
}
