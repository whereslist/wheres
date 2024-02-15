package com.whereslist.api.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.whereslist.api.exception.ArgumentNullException;
import com.whereslist.api.exception.CollectionEmptyException;
import com.whereslist.api.exception.CollectionNullException;
import com.whereslist.api.exception.ElementNotFoundException;
import com.whereslist.api.model.enumerator.PriceRange;

import jakarta.annotation.Nullable;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.FetchType;
import jakarta.persistence.OneToMany;
import jakarta.validation.constraints.Max;

/**
 * Represents the review information for a resource. The review contains the
 * average score, average price range, and a list of evaluations given by
 * clients.
 * 
 * Can be null.
 * 
 * @since 1.0
 * @author Pedro Lucas
 */
@Embeddable
public final class Review {

	/** (Optional) The evaluations given by the clients. */
	@JsonIgnore
	@OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
	private List<Evaluation> evaluations = new ArrayList<>();

	/** (Optional) The average of the ratings from the evaluations. */
	@Max(value = 10, message = "The score must be at most 10")
	@Nullable
	private int score;

	/** (Optional) The average of the price ranges from the evaluations. */
	@Column(length = 20)
	private String priceRange;

	/** Constructs an empty review. */
	public Review() {
	}

	/**
	 * Constructs a Review with the given parameters.
	 * 
	 * @param evaluations The list of evaluations given by clients.
	 * @param score       The average score of the evaluations.
	 * @param priceRange  The average price range of the evaluations.
	 * 
	 */
	public Review(List<Evaluation> evaluations, int score, String priceRange) {
		this.evaluations = evaluations;
		this.score = score;
		this.priceRange = priceRange;
	}

	/**
	 * Updates the score to an integer average of the score.
	 */
	private void updateScore() {
		this.score = new BigDecimal(this.evaluations.stream().mapToInt(Evaluation::getRating).sum())
				.divide(new BigDecimal(evaluations.size()), RoundingMode.HALF_UP).intValue();
	}

	/**
	 * Updates the price range.
	 */
	private void updatePriceRange() {
		Map<PriceRange, Integer> priceRangeCount = new HashMap<>();

		for (Evaluation evaluation : this.evaluations) {
			PriceRange currentPriceRange = evaluation.getPriceRange();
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
			this.priceRange = mostFrequentPriceRange.toString();
		}
	}

	public List<Evaluation> getEvaluations() {
		return evaluations;
	}

	public void setEvaluations(List<Evaluation> evaluations) {
		this.evaluations = evaluations;
		updateScore();
		updatePriceRange();
	}

	public void addEvaluation(Evaluation evaluation) {
		if (evaluation == null) {
			throw new ArgumentNullException("Evaluation");
		}
		if (this.evaluations == null) {
			this.evaluations = new ArrayList<>();
		}
		this.evaluations.add(evaluation);
		updateScore();
		updatePriceRange();
	}

	public void removeEvaluation(Evaluation evaluation) {
		if (evaluation == null) {
			throw new ArgumentNullException("Evaluation");
		}
		if (this.evaluations == null) {
			throw new CollectionNullException("Evaluations");
		}

		if (this.evaluations.isEmpty()) {
			throw new CollectionEmptyException("Evaluations");
		}
		if (!this.evaluations.contains(evaluation)) {
			throw new ElementNotFoundException("Evaluation");
		}
		this.evaluations.remove(evaluation);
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
