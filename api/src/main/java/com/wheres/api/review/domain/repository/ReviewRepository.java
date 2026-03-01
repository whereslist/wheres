package com.wheres.api.review.domain.repository;

import com.wheres.api.review.domain.entity.Review;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ReviewRepository {
    Page<Review> findByPlaceAliasName(String aliasName, Pageable pageable);
    Page<Review> findByServiceSlug(String slug, Pageable pageable);
}
