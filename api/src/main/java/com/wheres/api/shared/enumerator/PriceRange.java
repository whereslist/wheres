package com.wheres.api.shared.enumerator;

import java.math.BigDecimal;
import java.util.Locale;
import java.util.ResourceBundle;

/**
 * Enumeration representing different price ranges. These ranges are listed in
 * ascending order of price, derived from average spent thresholds.
 *
 * @author Pedro Lucas
 * @since 1.0
 */
public enum PriceRange {
    CHEAP("cheap", 0),
    ECONOMICAL("economical", 1),
    MODERATE("moderate", 2),
    ELEVATED("elevated", 3),
    EXPENSIVE("expensive", 4);

    private final String value;
    private final int level; // Added level for ordinal comparison

    PriceRange(String value, int level) {
        this.value = value;
        this.level = level;
    }

    public String getValue() {
        return value;
    }

    public int getLevel() {
        return level;
    }

    // Static method to get PriceRange from level
    public static PriceRange fromLevel(int level) {
        for (PriceRange range : PriceRange.values()) {
            if (range.level == level) {
                return range;
            }
        }
        throw new IllegalArgumentException("Invalid PriceRange level: " + level);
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
