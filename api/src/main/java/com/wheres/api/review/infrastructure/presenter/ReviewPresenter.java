package com.wheres.api.review.infrastructure.presenter;

import com.wheres.api.person.domain.entity.Person;
import com.wheres.api.review.application.dto.ReviewDTO;
import com.wheres.api.review.application.dto.ReviewSummaryDTO;
import com.wheres.api.review.application.dto.ReviewerDTO;
import com.wheres.api.review.domain.entity.Review;
import com.wheres.api.review.domain.entity.ReviewSummary;
import com.wheres.api.shared.feature.application.dto.PriceDTO;
import com.wheres.api.shared.feature.infrastructure.persistence.PriceEmbeddable;
import com.wheres.api.upload.domain.gateway.StorageGateway;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;
import com.wheres.api.shared.enumerator.PriceRange;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class ReviewPresenter {

    private final StorageGateway storageGateway;

    public ReviewPresenter(StorageGateway storageGateway) {
        this.storageGateway = storageGateway;
    }

    public ReviewSummaryDTO toReviewSummaryDTO(ReviewSummary summary) {
        if (summary == null) {
            return new ReviewSummaryDTO(0, null, null, null, null, null, null, null);
        }

        String priceRangeLabel = Optional.ofNullable(summary.getPriceRange())
                .map(pr -> pr.getDescription(LocaleContextHolder.getLocale()))
                .orElse(null);

        PriceDTO averageSpentDTO = null;
        if (summary.getAverageSpent() != null) {
            averageSpentDTO = new PriceDTO(summary.getAverageSpent().getPrice(), summary.getAverageSpent().getCurrency());
        }

        Map<Integer, Long> ratingBreakdown = null;
        Map<String, Long> priceRangeBreakdown = null;
        List<Review> reviews = summary.getReviews();
        if (reviews != null && !reviews.isEmpty()) {
            ratingBreakdown = reviews.stream()
                    .filter(r -> r.getRating() != null)
                    .collect(Collectors.groupingBy(
                            r -> (int) Math.round(r.getRating()),
                            Collectors.counting()
                    ));
            priceRangeBreakdown = reviews.stream()
                    .filter(r -> r.getPriceRange() != null)
                    .collect(Collectors.groupingBy(
                            r -> r.getPriceRange().name(),
                            Collectors.counting()
                    ));
        }

        return new ReviewSummaryDTO(
                Optional.ofNullable(summary.getReviewsQuantity()).orElse(0),
                summary.getScore(),
                summary.getRecommendationPercentage(),
                averageSpentDTO,
                summary.getPriceRange(),
                priceRangeLabel,
                ratingBreakdown,
                priceRangeBreakdown
        );
    }

    public ReviewDTO toReviewDTO(Review review) {
        if (review == null) {
            return null;
        }

        Person author = review.getPerson();
        ReviewerDTO reviewerDTO = null;

        if (author != null) {
            String personName = author.getProfile().getName();
            String personAliasName = author.getAliasName();
            String authorPhotoPath = author.getProfile().getPhotoUrl();
            String personPhotoUrl = authorPhotoPath != null ? generateSecurePhotoUrl(authorPhotoPath) : null;

            reviewerDTO = new ReviewerDTO(
                    personName,
                    personAliasName,
                    personPhotoUrl
            );
        }

        PriceDTO averageSpentDTO = null;
        PriceEmbeddable averageSpentEmbeddable = review.getAverageSpent();
        if (averageSpentEmbeddable != null) {
            averageSpentDTO = new PriceDTO(averageSpentEmbeddable.getPrice(), averageSpentEmbeddable.getCurrency());
        }

        return new ReviewDTO(
                review.getId(),
                review.getRating(),
                review.getRecommends(),
                review.getPriceRange(),
                review.getCommentary(),
                averageSpentDTO,
                review.getCreatedAt(),
                review.getUpdatedAt(),
                reviewerDTO
        );
    }

    private String generateSecurePhotoUrl(String photoPath) {
        return storageGateway.generateTemporaryAccessUrl(
                photoPath,
                Duration.ofMinutes(5)
        );
    }
}
