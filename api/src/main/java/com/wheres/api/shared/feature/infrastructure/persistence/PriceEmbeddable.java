package com.wheres.api.shared.feature.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.Locale;

/**
 * A price of a service. Can be null.
 *
 * @author Pedro Lucas
 * @since 1.0
 */
@Embeddable
@Getter
@Setter
@NoArgsConstructor
public class PriceEmbeddable {

    /* The price of the service. */
    private BigDecimal price;

    /**
     * The currency of the price.
     */
    @Column(length = 3)
    private Currency currency;

    /**
     * Constructs a Price with the price and the current locale of the user.
     *
     * @param price  The price of the service.
     * @param locale The current locale of the user.
     */
    public PriceEmbeddable(BigDecimal price, Locale locale) {
        this.price = price;
        this.currency = Currency.getInstance(locale);
    }

    public String getCurrencySymbol() {
        return currency.getSymbol();
    }
}