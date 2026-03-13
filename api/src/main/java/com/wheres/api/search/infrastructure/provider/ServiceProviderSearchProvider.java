package com.wheres.api.search.infrastructure.provider;

import com.wheres.api.search.domain.entity.SearchResult;
import com.wheres.api.search.domain.provider.SearchProvider;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
public class ServiceProviderSearchProvider implements SearchProvider<SearchResult> {

    private static final String INDEX_NAME = "service_providers";

    @Override
    public String getIndexName() {
        return INDEX_NAME;
    }

    @Override
    public SearchResult mapToSearchResult(Map<String, Object> source) {
        if (source == null) return null;

        Float rating = null;
        Object ratingObj = source.get("rating");
        if (ratingObj instanceof Number) {
            rating = ((Number) ratingObj).floatValue();
        }

        Double startingPrice = null;
        Object priceObj = source.get("startingPrice");
        if (priceObj instanceof Number) {
            startingPrice = ((Number) priceObj).doubleValue();
        }

        Integer reviewsCount = null;
        Object reviewsObj = source.get("reviewsCount");
        if (reviewsObj instanceof Number) {
            reviewsCount = ((Number) reviewsObj).intValue();
        }

        @SuppressWarnings("unchecked")
        List<String> tags = source.get("tags") instanceof List<?> rawList
                ? (List<String>) rawList
                : null;

        return SearchResult.forServiceProviderProfile(
                (String) source.get("aliasName"),
                (String) source.get("photoUrl"),
                (String) source.get("name"),
                (String) source.get("description"),
                rating,
                (String) source.get("categoryName"),
                startingPrice,
                (String) source.get("currency"),
                reviewsCount,
                tags,
                (String) source.get("availabilityNote")
        );
    }
}
