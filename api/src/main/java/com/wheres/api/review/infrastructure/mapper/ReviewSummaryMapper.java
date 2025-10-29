package com.wheres.api.review.infrastructure.mapper;

import com.wheres.api.review.domain.entity.ReviewSummary;
import com.wheres.api.review.infrastructure.persistence.ReviewSummaryEmbeddable;
import org.mapstruct.Mapper;

@Mapper(
        componentModel = "spring",
        uses = {ReviewMapper.class}
)
public interface ReviewSummaryMapper {
    ReviewSummary toDomain(ReviewSummaryEmbeddable reviewSummaryEmbeddable);

    ReviewSummaryEmbeddable toEntity(ReviewSummary reviewSummary);
}
