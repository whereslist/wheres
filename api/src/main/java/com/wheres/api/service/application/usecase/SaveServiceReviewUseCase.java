package com.wheres.api.service.application.usecase;

import com.wheres.api.account.application.usecase.GetCurrentAccountUseCase;
import com.wheres.api.review.domain.entity.Review;
import com.wheres.api.service.domain.repository.ServiceRepository;
import com.wheres.api.shared.enumerator.PriceRange;
import com.wheres.api.shared.exception.RecordNotFoundException;
import com.wheres.api.shared.feature.application.dto.PriceDTO;
import com.wheres.api.shared.feature.infrastructure.persistence.PriceEmbeddable;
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

    public SaveServiceReviewUseCase(ServiceRepository serviceRepository,
                                    GetCurrentAccountUseCase getCurrentAccountUseCase) {
        this.serviceRepository = serviceRepository;
        this.getCurrentAccountUseCase = getCurrentAccountUseCase;
    }

    @Transactional
    public void execute(String slug, Float rating, String commentary, PriceDTO averageSpentDTO, PriceRange priceRange) {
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
            if (commentary != null) reviewToUpdate.setCommentary(commentary);
            reviewToUpdate.setAverageSpent(averageSpentEmbeddable);
            if (priceRange != null) reviewToUpdate.setPriceRange(priceRange);
            reviewToUpdate.setUpdatedAt(LocalDate.now());
            service.updateReviewSummary();
        } else {
            var newReview = Review.builder()
                    .rating(rating)
                    .commentary(commentary)
                    .averageSpent(averageSpentEmbeddable)
                    .priceRange(priceRange)
                    .createdAt(LocalDate.now())
                    .person(person)
                    .build();
            service.addReview(newReview);
        }

        serviceRepository.save(service);
    }
}
