package com.wheres.api.place.application.usecase;

import com.wheres.api.account.application.usecase.GetCurrentAccountUseCase;
import com.wheres.api.place.domain.event.PlaceSavedEvent;
import com.wheres.api.place.domain.repository.PlaceRepository;
import com.wheres.api.review.domain.entity.Review;
import com.wheres.api.review.domain.model.ReviewedEntityType;
import com.wheres.api.shared.exception.RecordNotFoundException;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import com.wheres.api.shared.enumerator.PriceRange;
import com.wheres.api.shared.feature.application.dto.PriceDTO;
import com.wheres.api.shared.feature.infrastructure.persistence.PriceEmbeddable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

@Service
@Validated
public class SavePlaceReviewUseCase {
    private final PlaceRepository placeRepository;
    private final ApplicationEventPublisher eventPublisher;
    private final GetCurrentAccountUseCase getCurrentAccountUseCase;

    public SavePlaceReviewUseCase(PlaceRepository placeRepository,
                                   ApplicationEventPublisher eventPublisher,
                                   GetCurrentAccountUseCase getCurrentAccountUseCase) {
        this.placeRepository = placeRepository;
        this.eventPublisher = eventPublisher;
        this.getCurrentAccountUseCase = getCurrentAccountUseCase;
    }

    @Transactional
    public void execute(String placeAliasName, Float rating, Boolean recommends, String commentary, PriceDTO averageSpentDTO, PriceRange priceRange) {
        var place = placeRepository.findByAliasName(placeAliasName)
                .orElseThrow(() -> new RecordNotFoundException(placeAliasName));

        var currentUser = getCurrentAccountUseCase.execute();
        var person = currentUser.getPerson();

        PriceEmbeddable averageSpentEmbeddable = null;
        if (averageSpentDTO != null && averageSpentDTO.price() != null && averageSpentDTO.currency() != null) {
            averageSpentEmbeddable = new PriceEmbeddable();
            averageSpentEmbeddable.setPrice(averageSpentDTO.price());
            averageSpentEmbeddable.setCurrency(averageSpentDTO.currency());
        }

        Optional<Review> existingReview = place.findReviewByPerson(person);
        if (existingReview.isPresent()) {
            Review reviewToUpdate = existingReview.get();
            if (rating != null) {
                reviewToUpdate.setRating(rating);
            }
            if (recommends != null) {
                reviewToUpdate.setRecommends(recommends);
            }
            if (commentary != null) {
                reviewToUpdate.setCommentary(commentary);
            }
            if (averageSpentDTO != null) {
                reviewToUpdate.setAverageSpent(averageSpentEmbeddable);
            }
            if (priceRange != null) {
                reviewToUpdate.setPriceRange(priceRange);
            }
            reviewToUpdate.setUpdatedAt(LocalDate.now());
            place.updateReviewSummary();
        } else {
            var newReview = Review.builder()
                    .rating(rating)
                    .recommends(recommends)
                    .commentary(commentary)
                    .averageSpent(averageSpentEmbeddable)
                    .priceRange(priceRange)
                    .createdAt(java.time.Instant.now())
                    .person(person)
                    .reviewedEntitySlug(placeAliasName)
                    .reviewedEntityType(ReviewedEntityType.PLACE)
                    .build();
            place.addReview(newReview);
        }

        var savedPlace = placeRepository.save(place);

        // Publish event to re-index the place in Elasticsearch (updates rating and priceRange)
        eventPublisher.publishEvent(new PlaceSavedEvent(savedPlace));
    }
}
