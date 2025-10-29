package com.wheres.api.place.application.usecase;

import com.wheres.api.account.application.usecase.GetCurrentAccountUseCase;
import com.wheres.api.place.domain.repository.PlaceRepository;
import com.wheres.api.review.domain.entity.Review;
import com.wheres.api.shared.enumerator.PriceRange;
import com.wheres.api.shared.exception.RecordNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
public class AddPlaceReviewUseCase {
    private final PlaceRepository placeRepository;
    private final GetCurrentAccountUseCase getCurrentAccountUseCase;

    public AddPlaceReviewUseCase(PlaceRepository placeRepository, GetCurrentAccountUseCase getCurrentAccountUseCase) {
        this.placeRepository = placeRepository;
        this.getCurrentAccountUseCase = getCurrentAccountUseCase;
    }

    @Transactional
    public void execute(String placeAliasName, Integer rating, String commentary, PriceRange priceRange) {
        var place = placeRepository.findByAliasName(placeAliasName)
                .orElseThrow(() -> new RecordNotFoundException(placeAliasName));
        var currentUser = getCurrentAccountUseCase.execute();
        var person = currentUser.getPerson();

        var newReview = Review.builder().rating(rating)
                .commentary(commentary)
                .priceRange(priceRange)
                .person(person)
                .build();
        place.addReview(newReview);
        placeRepository.save(place);
    }
}
