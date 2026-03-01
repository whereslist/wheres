package com.wheres.api.service.application.usecase;

import com.wheres.api.account.application.usecase.GetCurrentAccountUseCase;
import com.wheres.api.review.domain.entity.Review;
import com.wheres.api.service.domain.repository.ServiceRepository;
import com.wheres.api.shared.exception.ElementNotFoundException;
import com.wheres.api.shared.exception.RecordNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
public class DeleteServiceReviewUseCase {

    private final ServiceRepository serviceRepository;
    private final GetCurrentAccountUseCase getCurrentAccountUseCase;

    public DeleteServiceReviewUseCase(ServiceRepository serviceRepository,
                                      GetCurrentAccountUseCase getCurrentAccountUseCase) {
        this.serviceRepository = serviceRepository;
        this.getCurrentAccountUseCase = getCurrentAccountUseCase;
    }

    @Transactional
    public void execute(String slug) {
        var service = serviceRepository.findBySlug(slug)
                .orElseThrow(() -> new RecordNotFoundException(slug));

        var currentUser = getCurrentAccountUseCase.execute();
        var person = currentUser.getPerson();

        Review reviewToRemove = service.findReviewByPerson(person)
                .orElseThrow(() -> new ElementNotFoundException("Review"));

        service.removeReview(reviewToRemove);

        serviceRepository.save(service);
    }
}
