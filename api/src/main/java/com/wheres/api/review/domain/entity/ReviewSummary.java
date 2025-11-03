package com.wheres.api.review.domain.entity;

import com.wheres.api.shared.enumerator.PriceRange;
import com.wheres.api.shared.exception.ArgumentNullException;
import com.wheres.api.shared.exception.CollectionEmptyException;
import com.wheres.api.shared.exception.CollectionNullException;
import com.wheres.api.shared.exception.ElementNotFoundException;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ReviewSummary {
    private List<Review> reviews = new ArrayList<>();
    private Integer score;
    private PriceRange priceRange;

    /**
     * Updates the score to an integer average of the score.
     */
    public void updateScore() {
        if (this.reviews == null || this.reviews.isEmpty()) {
            this.score = null;
            return;
        }
        this.score = new BigDecimal(this.reviews.stream()
                .mapToInt(Review::getRating).sum())
                .divide(new BigDecimal(reviews.size()), RoundingMode.HALF_UP)
                .intValue();
    }

    /**
     * Updates the price range.
     */
    public void updatePriceRange() {
        if (this.reviews == null || this.reviews.isEmpty()) {
            this.priceRange = null;
            return;
        }
        Map<PriceRange, Integer> priceRangeCount = new HashMap<>();

        for (Review r : this.reviews) {
            PriceRange currentPriceRange = r.getPriceRange();
            priceRangeCount.put(currentPriceRange, priceRangeCount.getOrDefault(currentPriceRange, 0) + 1);
        }

        PriceRange mostFrequentPriceRange = null;
        int maxCount = 0;

        for (Map.Entry<PriceRange, Integer> entry : priceRangeCount.entrySet()) {
            if (entry.getValue() > maxCount) {
                mostFrequentPriceRange = entry.getKey();
                maxCount = entry.getValue();
            }
        }
        if (mostFrequentPriceRange != null) {
            this.priceRange = mostFrequentPriceRange;
        }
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
        updatePriceRange();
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
        updatePriceRange();
    }
}
