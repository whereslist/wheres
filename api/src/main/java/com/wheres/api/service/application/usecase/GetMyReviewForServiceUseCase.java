package com.wheres.api.service.application.usecase;

import com.wheres.api.account.application.usecase.GetCurrentAccountUseCase;
import com.wheres.api.review.domain.entity.Review;
import com.wheres.api.service.domain.repository.ServiceRepository;
import com.wheres.api.shared.exception.RecordNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
public class GetMyReviewForServiceUseCase {

    private final GetCurrentAccountUseCase getCurrentAccountUseCase;
    private final ServiceRepository serviceRepository;

    public GetMyReviewForServiceUseCase(GetCurrentAccountUseCase getCurrentAccountUseCase,
                                        ServiceRepository serviceRepository) {
        this.getCurrentAccountUseCase = getCurrentAccountUseCase;
        this.serviceRepository = serviceRepository;
    }

    @Transactional(readOnly = true)
    public Review execute(String slug) {
        var service = serviceRepository.findBySlug(slug)
                .orElseThrow(() -> new RecordNotFoundException(slug));

        var currentUser = getCurrentAccountUseCase.execute();
        var person = currentUser.getPerson();

        return service.findReviewByPerson(person).orElse(null);
    }
}
