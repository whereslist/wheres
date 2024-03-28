package com.whereslist.api.shared.enumerator;

import java.util.ResourceBundle;

/**
 * Enumeration representing different price ranges. These ranges are listed in
 * ascending order of price.
 * 
 * @since 1.0
 * @author Pedro Lucas
 *
 */
public enum PriceRange {
	/**
	 * Represents the "cheap" price range.
	 */
	CHEAP("cheap"),
	/**
	 * Represents the "economical" price range.
	 */
	ECONOMICAL("economical"),
	/**
	 * Represents the "fair" price range.
	 */
	FAIR("fair"),
	/**
	 * Represents the "affordable" price range.
	 */
	AFFORDABLE("affordable"),
	/**
	 * Represents the "refined" price range.
	 */
	REFINED("refined"),
	/**
	 * Represents the "high standard" price range.
	 */
	HIGH_STANDARD("high_standard");

	private final String value;
	private static ResourceBundle bundle = ResourceBundle.getBundle("price_range");

	private PriceRange(String value) {
		this.value = value;
	}

	public String getValue() {
		return value;
	}

	public String getDescription() {
		return bundle.getString(value);
	}
}
