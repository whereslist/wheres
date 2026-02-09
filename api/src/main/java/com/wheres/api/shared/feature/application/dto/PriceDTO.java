package com.wheres.api.shared.feature.application.dto;

import java.math.BigDecimal;
import java.util.Currency;

public record PriceDTO(BigDecimal price, Currency currency) {
}
