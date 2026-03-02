package com.wheres.api.search.infrastructure.provider;

import com.wheres.api.search.domain.entity.SearchResult;
import com.wheres.api.search.domain.provider.SearchProvider;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class ProductSearchProvider implements SearchProvider<SearchResult> {

    private static final String INDEX_NAME = "products";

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

        return SearchResult.forProduct(
                INDEX_NAME,
                (String) source.get("slug"),
                (String) source.get("photoUrl"),
                (String) source.get("name"),
                (String) source.get("description"),
                (String) source.get("locationLabel"),
                price,
                (String) source.get("currency"),
                (String) source.get("condition"),
                (String) source.get("status")
        );
    }
}
