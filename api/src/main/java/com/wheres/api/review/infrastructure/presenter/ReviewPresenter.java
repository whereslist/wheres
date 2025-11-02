package com.wheres.api.review.infrastructure.presenter;

import com.wheres.api.person.domain.entity.Person;
import com.wheres.api.review.application.dto.ReviewDTO;
import com.wheres.api.review.application.dto.ReviewSummaryDTO;
import com.wheres.api.review.application.dto.ReviewerDTO;
import com.wheres.api.review.domain.entity.Review;
import com.wheres.api.review.domain.entity.ReviewSummary;
import com.wheres.api.upload.domain.gateway.StorageGateway;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.List;
import java.util.Optional;

@Component
public class ReviewPresenter {

    private final StorageGateway storageGateway;

    public ReviewPresenter(StorageGateway storageGateway) {
        this.storageGateway = storageGateway;
    }

    public ReviewSummaryDTO toReviewSummaryDTO(ReviewSummary summary) {
        if (summary == null) {
            return new ReviewSummaryDTO(List.of(), null, null, null);
        }

        List<ReviewDTO> reviewDTOs = Optional.ofNullable(summary.getReviews())
                .orElse(List.of())
                .stream()
                .map(this::toReviewDTO)
                .toList();

        String priceRangeLabel = Optional.ofNullable(summary.getPriceRange())
                .map(pr -> pr.getDescription(LocaleContextHolder.getLocale()))
                .orElse(null);

        return new ReviewSummaryDTO(
                reviewDTOs,
                summary.getScore(),
                summary.getPriceRange(),
                priceRangeLabel
        );
    }

    public ReviewDTO toReviewDTO(Review review) {
        if (review == null) {
            return null;
        }

        Person author = review.getPerson();
        String personName = null;
        String personPhotoUrl = null;
        String personAliasName = null;

        ReviewerDTO reviewerDTO = null;

        if (author != null) {
            personName = author.getProfile().getName();
            personAliasName = author.getAliasName();
            String authorPhotoPath = author.getProfile().getPhotoUrl();
            personPhotoUrl = authorPhotoPath != null ? generateSecurePhotoUrl(authorPhotoPath) : null;

            reviewerDTO = new ReviewerDTO(
                    personName,
                    personAliasName,
                    personPhotoUrl
            );
        }

        return new ReviewDTO(
                review.getId(),
                review.getRating(),
                review.getCommentary(),
                review.getPriceRange(),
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