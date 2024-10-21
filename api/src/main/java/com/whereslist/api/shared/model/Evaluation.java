package com.whereslist.api.shared.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.whereslist.api.review.entity.Review;
import com.whereslist.api.shared.enumerator.PriceRange;
import com.whereslist.api.shared.exception.ArgumentNullException;
import com.whereslist.api.shared.exception.CollectionEmptyException;
import com.whereslist.api.shared.exception.CollectionNullException;
import com.whereslist.api.shared.exception.ElementNotFoundException;
import jakarta.persistence.*;
import jakarta.validation.constraints.Max;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

/**
 * Represents the evaluation information for a resource. The evaluation contains
 * the average score, average price range, and a list of reviews given by
 * clients.
 * Can be null.
 *
 * @author Pedro Lucas
 * @since 1.0
 */
@Embeddable
public final class Evaluation {

    /**
     * (Optional) The reviews given by the clients.
     */
    @JsonIgnore
    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Review> reviews = new ArrayList<>();

    /**
     * (Optional) The average of the ratings from the reviews.
     */
    @Max(value = 10, message = "The score must be at most 10")
    private Integer score;

    /**
     * (Optional) The average of the price ranges from the reviews.
     */
    @Column(length = 20)
    private String priceRange;

    /**
     * Constructs an empty review.
     */
    public Evaluation() {
    }

    /**
     * Constructs a Review with the given parameters.
     *
     * @param reviews    The list of reviews given by clients.
     * @param score      The average score of the reviews.
     * @param priceRange The average price range of the reviews.
     */
    public Evaluation(List<Review> reviews, int score, String priceRange) {
        this.reviews = reviews;
        this.score = score;
        this.priceRange = priceRange;
    }

    /**
     * Updates the score to an integer average of the score.
     */
    private void updateScore() {
        this.score = new BigDecimal(this.reviews.stream().mapToInt(Review::getRating).sum())
                .divide(new BigDecimal(reviews.size()), RoundingMode.HALF_UP).intValue();
    }

    /**
     * Updates the price range.
     */
    private void updatePriceRange() {
        Map<PriceRange, Integer> priceRangeCount = new HashMap<>();

        for (Review evaluation : this.reviews) {
            PriceRange currentPriceRange = evaluation.getPriceRange();
            priceRangeCount.put(currentPriceRange, priceRangeCount.getOrDefault(currentPriceRange, 0) + 1);
        }

        PriceRange mostFrequentPriceRange = null;
        int maxCount = 0;

        for (Entry<PriceRange, Integer> entry : priceRangeCount.entrySet()) {
            if (entry.getValue() > maxCount) {
                mostFrequentPriceRange = entry.getKey();
                maxCount = entry.getValue();
            }
        }
        if (mostFrequentPriceRange != null) {
            this.priceRange = mostFrequentPriceRange.toString();
        }
    }

    public List<Review> getReviews() {
        return reviews;
    }

    public void setReviews(List<Review> reviews) {
        this.reviews = reviews;
        updateScore();
        updatePriceRange();
    }

    public void addEvaluation(Review review) {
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

    public void removeEvaluation(Review review) {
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

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public String getPriceRange() {
        return priceRange;
    }

    public void setPriceRange(String priceRange) {
        this.priceRange = priceRange;
    }

}
