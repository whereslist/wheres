package com.wheres.api.serviceProvider.application.usecase;

import com.wheres.api.review.domain.entity.Review;
import com.wheres.api.review.domain.repository.ReviewRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
public class GetServiceProviderReviewsUseCase {

    private final ReviewRepository reviewRepository;

    public GetServiceProviderReviewsUseCase(ReviewRepository reviewRepository) {
        this.reviewRepository = reviewRepository;
    }

    @Transactional(readOnly = true)
    public Page<Review> execute(String aliasName, Integer rating, Pageable pageable) {
        return reviewRepository.findByServiceProviderAliasName(aliasName, rating, pageable);
    }

    @Transactional(readOnly = true)
    public Page<Review> execute(String aliasName, Integer rating, Pageable pageable, com.wheres.api.review.application.dto.ReviewListingFilter filter) {
        return reviewRepository.findByServiceProviderAliasName(aliasName, rating, pageable, filter);
    }
}
