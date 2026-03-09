package com.wheres.api.serviceProvider.application.usecase;

import com.wheres.api.account.application.usecase.GetCurrentAccountUseCase;
import com.wheres.api.serviceProviderDocument.application.usecase.IndexServiceProviderUseCase;
import com.wheres.api.serviceProvider.domain.entity.ServiceProvider;
import com.wheres.api.serviceProvider.domain.repository.ServiceProviderRepository;
import com.wheres.api.review.domain.entity.Review;
import com.wheres.api.review.domain.model.ReviewedEntityType;
import com.wheres.api.shared.exception.RecordNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Optional;

@Service
@Validated
public class SaveServiceProviderReviewUseCase {

    private final ServiceProviderRepository professionalRepository;
    private final GetCurrentAccountUseCase getCurrentAccountUseCase;
    private final IndexServiceProviderUseCase indexProfessionalUseCase;

    public SaveServiceProviderReviewUseCase(ServiceProviderRepository professionalRepository,
                                         GetCurrentAccountUseCase getCurrentAccountUseCase,
                                         IndexServiceProviderUseCase indexProfessionalUseCase) {
        this.professionalRepository = professionalRepository;
        this.getCurrentAccountUseCase = getCurrentAccountUseCase;
        this.indexProfessionalUseCase = indexProfessionalUseCase;
    }

    @Transactional
    public void execute(String aliasName, Float rating, Boolean recommends, String commentary) {
        ServiceProvider professional = professionalRepository.findByAliasName(aliasName)
                .orElseThrow(() -> new RecordNotFoundException(aliasName));

        var currentUser = getCurrentAccountUseCase.execute();
        var person = currentUser.getPerson();

        Optional<Review> existingReview = professional.findReviewByPerson(person);
        if (existingReview.isPresent()) {
            Review reviewToUpdate = existingReview.get();
            if (rating != null) reviewToUpdate.setRating(rating);
            if (recommends != null) reviewToUpdate.setRecommends(recommends);
            if (commentary != null) reviewToUpdate.setCommentary(commentary);
            reviewToUpdate.setUpdatedAt(LocalDate.now());
            professional.updateReviewSummary();
        } else {
            var newReview = Review.builder()
                    .rating(rating)
                    .recommends(recommends)
                    .commentary(commentary)
                    .createdAt(Instant.now())
                    .person(person)
                    .reviewedEntitySlug(aliasName)
                    .reviewedEntityType(ReviewedEntityType.SERVICE_PROVIDER)
                    .build();
            professional.addReview(newReview);
        }

        ServiceProvider saved = professionalRepository.save(professional);
        indexProfessionalUseCase.execute(saved);
    }
}
