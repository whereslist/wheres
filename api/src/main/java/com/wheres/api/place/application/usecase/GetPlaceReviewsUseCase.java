package com.wheres.api.place.application.usecase;

import com.wheres.api.review.domain.entity.Review;
import com.wheres.api.review.domain.repository.ReviewRepository;
import com.wheres.api.review.application.dto.ReviewListingFilter;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
public class GetPlaceReviewsUseCase {

    private final ReviewRepository reviewRepository;

    public GetPlaceReviewsUseCase(ReviewRepository reviewRepository) {
        this.reviewRepository = reviewRepository;
    }

    @Transactional(readOnly = true)
    public Page<Review> execute(String placeAliasName, Integer rating, Pageable pageable) {
        return reviewRepository.findByPlaceAliasName(placeAliasName, rating, pageable);
    }

    @Transactional(readOnly = true)
    public Page<Review> execute(String placeAliasName, Integer rating, Pageable pageable, ReviewListingFilter filter) {
        return reviewRepository.findByPlaceAliasName(placeAliasName, rating, pageable, filter);
    }
}
