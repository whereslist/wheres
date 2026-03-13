package com.wheres.api.review.domain.repository;

import com.wheres.api.review.domain.entity.Review;
import com.wheres.api.review.application.dto.ReviewListingFilter;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Set;

public interface ReviewRepository {
    Page<Review> findByPlaceAliasName(String aliasName, Integer rating, Pageable pageable);
    Page<Review> findByServiceSlug(String slug, Integer rating, Pageable pageable);
    Page<Review> findByServiceProviderAliasName(String aliasName, Integer rating, Pageable pageable);
    Page<Review> findByPlaceAliasName(String aliasName, Integer rating, Pageable pageable, ReviewListingFilter filter);
    Page<Review> findByServiceSlug(String slug, Integer rating, Pageable pageable, ReviewListingFilter filter);
    Page<Review> findByServiceProviderAliasName(String aliasName, Integer rating, Pageable pageable, ReviewListingFilter filter);
    /** Feed: get recent reviews made BY persons whose alias names are in the given set. */
    List<Review> findByReviewerAliasNames(Set<String> aliasNames, int limit);
}
