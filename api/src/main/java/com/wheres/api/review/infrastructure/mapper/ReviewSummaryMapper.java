package com.wheres.api.review.infrastructure.mapper;

import com.wheres.api.review.domain.entity.ReviewSummary;
import com.wheres.api.review.infrastructure.persistence.ReviewSummaryEmbeddable;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(
        componentModel = "spring",
        uses = {ReviewMapper.class}
)
public interface ReviewSummaryMapper {
    @Mapping(source = "reviewEntities", target = "reviews")
    @Mapping(source = "score", target = "score")
    @Mapping(source = "averageSpent", target = "averageSpent")
    @Mapping(source = "priceRange", target = "priceRange")
    @Mapping(source = "recommendationPercentage", target = "recommendationPercentage")
    ReviewSummary toDomain(ReviewSummaryEmbeddable reviewSummaryEmbeddable);

    @Mapping(source = "reviews", target = "reviewEntities")
    @Mapping(source = "priceRange", target = "priceRange")
    @Mapping(source = "recommendationPercentage", target = "recommendationPercentage")
    ReviewSummaryEmbeddable toEmbeddable(ReviewSummary reviewSummary);

    @AfterMapping
    default void updateReviewSummaryCalculatedFields(ReviewSummaryEmbeddable source, @MappingTarget ReviewSummary target) {
        target.updateScore();
        target.updateAverageSpent();
        target.updatePriceRange();
        target.updateRecommendationPercentage();
    }
}
