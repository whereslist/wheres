package com.wheres.api.review.infrastructure.persistence;

import com.wheres.api.review.domain.entity.Review;
import com.wheres.api.review.domain.repository.ReviewRepository;
import com.wheres.api.review.infrastructure.mapper.ReviewMapper;
import com.wheres.api.review.application.dto.ReviewListingFilter;
import com.wheres.api.review.infrastructure.persistence.ReviewSpecifications;
import com.wheres.api.review.domain.model.ReviewedEntityType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.JpaSort;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Set;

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
    public Page<Review> findByPlaceAliasName(String aliasName, Integer rating, Pageable pageable) {
        return springDataReviewRepository.findByPlaceAliasName(aliasName, rating, pageable)
                .map(reviewMapper::toDomain);
    }

    @Override
    public Page<Review> findByPlaceAliasName(String aliasName, Integer rating, Pageable pageable, ReviewListingFilter filter) {
        var spec = ReviewSpecifications.forReviewedEntity(ReviewedEntityType.PLACE, aliasName, filter);
        return springDataReviewRepository.findAll(spec, pageable).map(reviewMapper::toDomain);
    }

    @Override
    public Page<Review> findByServiceSlug(String slug, Integer rating, Pageable pageable) {
        return springDataReviewRepository.findByServiceSlug(slug, rating, pageable)
                .map(reviewMapper::toDomain);
    }

    @Override
    public Page<Review> findByServiceSlug(String slug, Integer rating, Pageable pageable, ReviewListingFilter filter) {
        var spec = ReviewSpecifications.forReviewedEntity(ReviewedEntityType.SERVICE, slug, filter);
        return springDataReviewRepository.findAll(spec, pageable).map(reviewMapper::toDomain);
    }

    @Override
    public Page<Review> findByServiceProviderAliasName(String aliasName, Integer rating, Pageable pageable) {
        return springDataReviewRepository.findByServiceProviderAliasName(aliasName, rating, pageable)
                .map(reviewMapper::toDomain);
    }

    @Override
    public Page<Review> findByServiceProviderAliasName(String aliasName, Integer rating, Pageable pageable, ReviewListingFilter filter) {
        var spec = ReviewSpecifications.forReviewedEntity(
                ReviewedEntityType.SERVICE_PROVIDER, aliasName, filter);
        return springDataReviewRepository.findAll(spec, pageable).map(reviewMapper::toDomain);
    }

    @Override
    public List<Review> findByReviewerAliasNames(Set<String> aliasNames, int limit) {
        if (aliasNames == null || aliasNames.isEmpty()) return List.of();
        return springDataReviewRepository
                .findByReviewerAliasNames(aliasNames, PageRequest.of(0, limit, JpaSort.unsafe(Sort.Direction.DESC, "r.createdAt")))
                .stream()
                .map(reviewMapper::toDomain)
                .toList();
    }
}
