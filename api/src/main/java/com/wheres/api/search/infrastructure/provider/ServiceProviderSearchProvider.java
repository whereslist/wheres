package com.wheres.api.search.infrastructure.provider;

import com.wheres.api.search.domain.entity.SearchResult;
import com.wheres.api.search.domain.provider.SearchProvider;
import org.springframework.stereotype.Component;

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

        return SearchResult.forServiceProviderProfile(
                (String) source.get("aliasName"),
                (String) source.get("photoUrl"),
                (String) source.get("name"),
                (String) source.get("description"),
                rating
        );
    }
}
