package com.wheres.api.review.infrastructure.mapper;

import com.wheres.api.review.domain.entity.ReviewSummary;
import com.wheres.api.review.infrastructure.persistence.ReviewSummaryEmbeddable;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(
        componentModel = "spring",
        uses = {ReviewMapper.class}
)
public interface ReviewSummaryMapper {
    @Mapping(source = "reviewEntities", target = "reviews")
    ReviewSummary toDomain(ReviewSummaryEmbeddable reviewSummaryEmbeddable);

    @Mapping(source = "reviews", target = "reviewEntities")
    ReviewSummaryEmbeddable toEmbeddable(ReviewSummary reviewSummary);
}
