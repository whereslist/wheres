package com.wheres.api.place.application.usecase;

import com.wheres.api.account.application.usecase.GetCurrentAccountUseCase;
import com.wheres.api.place.domain.repository.PlaceRepository;
import com.wheres.api.review.domain.entity.Review;
import com.wheres.api.shared.enumerator.PriceRange;
import com.wheres.api.shared.exception.RecordNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDate;
import java.util.Optional;

@Service
@Validated
public class SavePlaceReviewUseCase {
    private final PlaceRepository placeRepository;
    private final GetCurrentAccountUseCase getCurrentAccountUseCase;

    public SavePlaceReviewUseCase(PlaceRepository placeRepository, GetCurrentAccountUseCase getCurrentAccountUseCase) {
        this.placeRepository = placeRepository;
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

        placeRepository.save(place);
    }
}