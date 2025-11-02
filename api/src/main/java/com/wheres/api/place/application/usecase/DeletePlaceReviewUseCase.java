package com.wheres.api.place.application.usecase;

import com.wheres.api.account.application.usecase.GetCurrentAccountUseCase;
import com.wheres.api.place.domain.repository.PlaceRepository;
import com.wheres.api.review.domain.entity.Review;
import com.wheres.api.shared.exception.ElementNotFoundException;
import com.wheres.api.shared.exception.RecordNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
public class DeletePlaceReviewUseCase {

    private final PlaceRepository placeRepository;
    private final GetCurrentAccountUseCase getCurrentAccountUseCase;

    public DeletePlaceReviewUseCase(
            PlaceRepository placeRepository,
            GetCurrentAccountUseCase getCurrentAccountUseCase) {
        this.placeRepository = placeRepository;
        this.getCurrentAccountUseCase = getCurrentAccountUseCase;
    }

    @Transactional
    public void execute(String placeAliasName) {
        var place = placeRepository.findByAliasName(placeAliasName)
                .orElseThrow(() -> new RecordNotFoundException(placeAliasName));

        var currentUser = getCurrentAccountUseCase.execute();
        var person = currentUser.getPerson();

        Review reviewToRemove = place.findReviewByPerson(person)
                .orElseThrow(() -> new ElementNotFoundException("Review"));

        place.removeReview(reviewToRemove);

        placeRepository.save(place);
    }
}