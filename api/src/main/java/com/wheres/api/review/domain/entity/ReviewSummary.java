package com.wheres.api.review.domain.entity;

import com.wheres.api.shared.enumerator.PriceRange;
import com.wheres.api.shared.exception.ArgumentNullException;
import com.wheres.api.shared.exception.CollectionEmptyException;
import com.wheres.api.shared.exception.CollectionNullException;
import com.wheres.api.shared.exception.ElementNotFoundException;
import com.wheres.api.shared.feature.infrastructure.persistence.PriceEmbeddable;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.context.i18n.LocaleContextHolder;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Currency;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ReviewSummary {
    private List<Review> reviews = new ArrayList<>();
    private Integer reviewsQuantity;
    private Double score;
    private Double recommendationPercentage;
    private PriceEmbeddable averageSpent;
    private PriceRange priceRange;

    /**
     * Updates the score to an integer average of the ratings.
     */
    public void updateScore() {
        if (this.reviews == null || this.reviews.isEmpty()) {
            this.reviewsQuantity = 0;
            this.score = null;
            this.recommendationPercentage = null;
            return;
        }
        this.reviewsQuantity = this.reviews.size();
        this.score = this.reviews.stream()
                .mapToDouble(Review::getRating)
                .average()
                .orElse(0.0);
        updateRecommendationPercentage();
    }

    /**
     * Updates the recommendation percentage: (recommends=true / total with recommends) * 100.
     */
    public void updateRecommendationPercentage() {
        if (this.reviews == null || this.reviews.isEmpty()) {
            this.recommendationPercentage = null;
            return;
        }
        long totalWithRecommendation = this.reviews.stream()
                .filter(r -> r.getRecommends() != null)
                .count();
        if (totalWithRecommendation == 0) {
            this.recommendationPercentage = null;
            return;
        }
        long recommends = this.reviews.stream()
                .filter(r -> Boolean.TRUE.equals(r.getRecommends()))
                .count();
        this.recommendationPercentage = (recommends * 100.0) / totalWithRecommendation;
    }

    /**
     * Updates the average spent to the median of all reviews' averageSpent values.
     */
    public void updateAverageSpent() {
        if (this.reviews == null || this.reviews.isEmpty()) {
            this.averageSpent = null;
            return;
        }
        List<PriceEmbeddable> values = this.reviews.stream()
                .map(Review::getAverageSpent)
                .filter(Objects::nonNull)
                .sorted(Comparator.comparing(PriceEmbeddable::getPrice)) // Sort by price
                .toList();

        if (values.isEmpty()) {
            this.averageSpent = null;
            return;
        }
        int size = values.size();
        BigDecimal medianPrice;
        Currency medianCurrency = values.get(0).getCurrency(); // Assuming all currencies are the same or pick first

        if (size % 2 == 0) {
            medianPrice = values.get(size / 2 - 1).getPrice()
                    .add(values.get(size / 2).getPrice())
                    .divide(BigDecimal.valueOf(2), 2, RoundingMode.HALF_UP);
        } else {
            medianPrice = values.get(size / 2).getPrice();
        }

        PriceEmbeddable newAverageSpent = new PriceEmbeddable();
        newAverageSpent.setPrice(medianPrice);
        newAverageSpent.setCurrency(medianCurrency); // Or use LocaleContextHolder.getLocale() if no currency in reviews
        this.averageSpent = newAverageSpent;
    }

    /**
     * Updates the price range to the median of all reviews' priceRange values.
     */
    public void updatePriceRange() {
        if (this.reviews == null || this.reviews.isEmpty()) {
            this.priceRange = null;
            return;
        }

        List<Integer> priceRangeLevels = this.reviews.stream()
                .map(Review::getPriceRange)
                .filter(Objects::nonNull)
                .map(PriceRange::getLevel)
                .sorted()
                .collect(Collectors.toList());

        if (priceRangeLevels.isEmpty()) {
            this.priceRange = null;
            return;
        }

        int medianLevel;
        int size = priceRangeLevels.size();
        if (size % 2 == 0) {
            // Even number of elements, take the average of the two middle elements
            medianLevel = (priceRangeLevels.get(size / 2 - 1) + priceRangeLevels.get(size / 2)) / 2;
        } else {
            // Odd number of elements, take the middle element
            medianLevel = priceRangeLevels.get(size / 2);
        }
        this.priceRange = PriceRange.fromLevel(medianLevel);
    }

    public void addReview(Review review) {
        if (review == null) {
            throw new ArgumentNullException("Review");
        }
        if (this.reviews == null) {
            this.reviews = new ArrayList<>();
        }
        this.reviews.add(review);
        updateScore();
        updateAverageSpent();
        updatePriceRange(); // Re-add this call
    }

    public void removeReview(Review review) {
        if (review == null) {
            throw new ArgumentNullException("Review");
        }
        if (this.reviews == null) {
            throw new CollectionNullException("Reviews");
        }

        if (this.reviews.isEmpty()) {
            throw new CollectionEmptyException("Reviews");
        }
        if (!this.reviews.contains(review)) {
            throw new ElementNotFoundException("Review");
        }
        this.reviews.remove(review);
        updateScore();
        updateAverageSpent();
        updatePriceRange(); // Re-add this call
    }
}
