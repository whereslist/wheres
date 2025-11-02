package com.wheres.api.shared.enumerator;

import java.util.Locale;
import java.util.ResourceBundle;

/**
 * Enumeration representing different price ranges. These ranges are listed in
 * ascending order of price.
 *
 * @author Pedro Lucas
 * @since 1.0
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

    PriceRange(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    /**
     * Gets the localized description of the price range based on the provided locale.
     *
     * @param locale The locale for which the description should be retrieved.
     * @return The localized description of the price range.
     */
    public String getDescription(Locale locale) {
        ResourceBundle bundle = ResourceBundle.getBundle("price_range", locale);
        return bundle.getString(this.value);
    }
}
