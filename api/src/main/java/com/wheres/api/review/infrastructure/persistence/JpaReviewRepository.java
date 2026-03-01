package com.wheres.api.review.infrastructure.persistence;

import com.wheres.api.review.domain.entity.Review;
import com.wheres.api.review.domain.repository.ReviewRepository;
import com.wheres.api.review.infrastructure.mapper.ReviewMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

@Repository
public class JpaReviewRepository implements ReviewRepository {

    private final SpringDataReviewRepository springDataReviewRepository;
    private final ReviewMapper reviewMapper;

    public JpaReviewRepository(SpringDataReviewRepository springDataReviewRepository,
                               ReviewMapper reviewMapper) {
        this.springDataReviewRepository = springDataReviewRepository;
        this.reviewMapper = reviewMapper;
    }

    @Override
    public Page<Review> findByPlaceAliasName(String aliasName, Pageable pageable) {
        return springDataReviewRepository.findByPlaceAliasName(aliasName, pageable)
                .map(reviewMapper::toDomain);
    }

    @Override
    public Page<Review> findByServiceSlug(String slug, Pageable pageable) {
        return springDataReviewRepository.findByServiceSlug(slug, pageable)
                .map(reviewMapper::toDomain);
    }
}
