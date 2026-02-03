package com.wheres.api.place.application.usecase;

import com.wheres.api.account.application.usecase.GetCurrentAccountUseCase;
import com.wheres.api.place.domain.event.PlaceSavedEvent;
import com.wheres.api.place.domain.repository.PlaceRepository;
import com.wheres.api.review.domain.entity.Review;
import com.wheres.api.shared.enumerator.PriceRange;
import com.wheres.api.shared.exception.RecordNotFoundException;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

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
    public void execute(String placeAliasName, Integer rating, String commentary, PriceRange priceRange) {
        var place = placeRepository.findByAliasName(placeAliasName)
                .orElseThrow(() -> new RecordNotFoundException(placeAliasName));

        var currentUser = getCurrentAccountUseCase.execute();
        var person = currentUser.getPerson();

        Optional<Review> existingReview = place.findReviewByPerson(person);
        if (existingReview.isPresent()) {
            Review reviewToUpdate = existingReview.get();
            if (rating != null) {
                reviewToUpdate.setRating(rating);
            }
            if (commentary != null) {
                reviewToUpdate.setCommentary(commentary);
            }
            if (priceRange != null) {
                reviewToUpdate.setPriceRange(priceRange);
            }
            reviewToUpdate.setUpdatedAt(LocalDate.now());
            place.updateReviewSummary();
        } else {
            var newReview = Review.builder()
                    .rating(rating)
                    .commentary(commentary)
                    .priceRange(priceRange)
                    .createdAt(LocalDate.now())
                    .person(person)
                    .build();
            place.addReview(newReview);
        }

        var savedPlace = placeRepository.save(place);
        
        // Publish event to re-index the place in Elasticsearch (updates rating and priceRange)
        eventPublisher.publishEvent(new PlaceSavedEvent(savedPlace));
    }
}