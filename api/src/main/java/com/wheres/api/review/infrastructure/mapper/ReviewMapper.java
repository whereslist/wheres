package com.wheres.api.review.infrastructure.mapper;

import com.wheres.api.person.infrastructure.mapper.PersonMapper;
import com.wheres.api.review.domain.entity.Review;
import com.wheres.api.review.infrastructure.persistence.ReviewEntity;
import com.wheres.api.shared.feature.infrastructure.persistence.PriceEmbeddable;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.springframework.context.i18n.LocaleContextHolder;

import java.math.BigDecimal;
import java.util.Currency;

@Mapper(
        componentModel = "spring",
        uses = {PersonMapper.class}
)
public interface ReviewMapper {

    @Mapping(target = "person", source = "personEntity")
    @Mapping(source = "priceRange", target = "priceRange")
    Review toDomain(ReviewEntity reviewEntity);

    @Mapping(target = "personEntity", source = "person")
    @Mapping(source = "priceRange", target = "priceRange")
    ReviewEntity toEntity(Review review);

    default PriceEmbeddable map(BigDecimal value) {
        if (value == null) {
            return null;
        }
        PriceEmbeddable priceEmbeddable = new PriceEmbeddable();
        priceEmbeddable.setPrice(value);
        // Default to current locale's currency, or USD if not available
        priceEmbeddable.setCurrency(Currency.getInstance(LocaleContextHolder.getLocale()));
        return priceEmbeddable;
    }

    default BigDecimal map(PriceEmbeddable value) {
        if (value == null) {
            return null;
        }
        return value.getPrice();
    }
}
