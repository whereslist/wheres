package com.wheres.api.search.infrastructure.provider;

import com.wheres.api.search.domain.entity.SearchResult;
import com.wheres.api.search.domain.provider.SearchProvider;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class ServiceSearchProvider implements SearchProvider<SearchResult> {

    private static final String INDEX_NAME = "services";

    @Override
    public String getIndexName() {
        return INDEX_NAME;
    }

    @Override
    public SearchResult mapToSearchResult(Map<String, Object> source) {
        if (source == null) return null;

        Double price = null;
        Object priceObj = source.get("price");
        if (priceObj instanceof Number) {
            price = ((Number) priceObj).doubleValue();
        }

        Float rating = null;
        Object ratingObj = source.get("rating");
        if (ratingObj instanceof Number) {
            rating = ((Number) ratingObj).floatValue();
        }

        String mode = (String) source.get("mode");

        return SearchResult.forService(
                INDEX_NAME,
                (String) source.get("slug"),
                (String) source.get("photoUrl"),
                (String) source.get("name"),
                (String) source.get("description"),
                (String) source.get("locationLabel"),
                price,
                (String) source.get("currency"),
                (String) source.get("priceUnit"),
                (String) source.get("status"),
                mode,
                rating
        );
    }
}
