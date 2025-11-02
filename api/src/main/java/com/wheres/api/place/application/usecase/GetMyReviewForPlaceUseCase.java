package com.wheres.api.place.application.usecase;

import com.wheres.api.account.application.usecase.GetCurrentAccountUseCase;
import com.wheres.api.place.domain.repository.PlaceRepository;
import com.wheres.api.review.domain.entity.Review;
import com.wheres.api.shared.exception.RecordNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
public class GetMyReviewForPlaceUseCase {
    private final GetCurrentAccountUseCase getCurrentAccountUseCase;
    private final PlaceRepository placeRepository;

    public GetMyReviewForPlaceUseCase(
            GetCurrentAccountUseCase getCurrentAccountUseCase,
            PlaceRepository placeRepository) {
        this.getCurrentAccountUseCase = getCurrentAccountUseCase;
        this.placeRepository = placeRepository;
    }

    @Transactional(readOnly = true)
    public Review execute(String placeAliasName) {

        var place = placeRepository.findByAliasName(placeAliasName)
                .orElseThrow(() -> new RecordNotFoundException(placeAliasName));

        var currentUser = getCurrentAccountUseCase.execute();
        var person = currentUser.getPerson();

        var existingReview = place.findReviewByPerson(person);
        return existingReview.orElse(null);
    }
}
