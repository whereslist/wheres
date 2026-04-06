package com.wheres.api.service.application.usecase;

import com.wheres.api.account.application.usecase.GetCurrentAccountUseCase;
import com.wheres.api.review.domain.entity.Review;
import com.wheres.api.review.domain.model.ReviewedEntityType;
import com.wheres.api.service.domain.event.ServiceSavedEvent;
import com.wheres.api.service.domain.repository.ServiceRepository;
import com.wheres.api.shared.enumerator.PriceRange;
import com.wheres.api.shared.exception.RecordNotFoundException;
import com.wheres.api.shared.feature.application.dto.PriceDTO;
import com.wheres.api.shared.feature.infrastructure.persistence.PriceEmbeddable;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDate;
import java.util.Optional;

@Service
@Validated
public class SaveServiceReviewUseCase {

    private final ServiceRepository serviceRepository;
    private final GetCurrentAccountUseCase getCurrentAccountUseCase;
    private final ApplicationEventPublisher eventPublisher;

    public SaveServiceReviewUseCase(ServiceRepository serviceRepository,
                                    GetCurrentAccountUseCase getCurrentAccountUseCase,
                                    ApplicationEventPublisher eventPublisher) {
        this.serviceRepository = serviceRepository;
        this.getCurrentAccountUseCase = getCurrentAccountUseCase;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public void execute(String slug, Float rating, Boolean recommends, String commentary, PriceDTO averageSpentDTO, PriceRange priceRange) {
        var service = serviceRepository.findBySlug(slug)
                .orElseThrow(() -> new RecordNotFoundException(slug));

        var currentUser = getCurrentAccountUseCase.execute();
        var person = currentUser.getPerson();

        PriceEmbeddable averageSpentEmbeddable = null;
        if (averageSpentDTO != null && averageSpentDTO.price() != null && averageSpentDTO.currency() != null) {
            averageSpentEmbeddable = new PriceEmbeddable();
            averageSpentEmbeddable.setPrice(averageSpentDTO.price());
            averageSpentEmbeddable.setCurrency(averageSpentDTO.currency());
        }

        Optional<Review> existingReview = service.findReviewByPerson(person);
        if (existingReview.isPresent()) {
            Review reviewToUpdate = existingReview.get();
            if (rating != null) reviewToUpdate.setRating(rating);
            if (recommends != null) reviewToUpdate.setRecommends(recommends);
            if (commentary != null) reviewToUpdate.setCommentary(commentary);
            if (averageSpentDTO != null) {
                reviewToUpdate.setAverageSpent(averageSpentEmbeddable);
            }
            if (priceRange != null) reviewToUpdate.setPriceRange(priceRange);
            reviewToUpdate.setUpdatedAt(LocalDate.now());
            service.updateReviewSummary();
        } else {
            var newReview = Review.builder()
                    .rating(rating)
                    .recommends(recommends)
                    .commentary(commentary)
                    .averageSpent(averageSpentEmbeddable)
                    .priceRange(priceRange)
                    .createdAt(java.time.Instant.now())
                    .person(person)
                    .reviewedEntitySlug(slug)
                    .reviewedEntityType(ReviewedEntityType.SERVICE)
                    .build();
            service.addReview(newReview);
        }

        var savedService = serviceRepository.save(service);
        eventPublisher.publishEvent(new ServiceSavedEvent(savedService));
    }
}
