package com.wheres.api.search.infrastructure.provider;

import com.wheres.api.search.domain.entity.SearchPlaceResult;
import com.wheres.api.search.domain.provider.SearchProvider;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
public class PlaceSearchProvider implements SearchProvider<SearchPlaceResult> {

    private static final String INDEX_NAME = "places";

    @Override
    public String getIndexName() {
        return INDEX_NAME;
    }

    @Override
    public SearchPlaceResult mapToSearchResult(Map<String, Object> source) {
        if (source == null) return null;

        Float rating = null;
        Object ratingObj = source.get("rating");
        if (ratingObj instanceof Map) {
            Object sourceValue = ((Map<?, ?>) ratingObj).get("source");
            if (sourceValue != null) {
                try {
                    rating = Float.parseFloat(sourceValue.toString());
                } catch (NumberFormatException e) {
                    // Log or handle error if parsing fails
                }
            }
        } else if (ratingObj instanceof Number) {
            rating = ((Number) ratingObj).floatValue();
        }

        Long followerCount = null;
        Object followerCountObj = source.get("followerCount");
        if (followerCountObj instanceof Number) {
            followerCount = ((Number) followerCountObj).longValue();
        }

        @SuppressWarnings("unchecked")
        List<String> tags = source.get("tags") instanceof List<?> rawList
                ? (List<String>) rawList
                : null;

        return new SearchPlaceResult(
                (String) source.get("type"),
                (String) source.get("aliasName"),
                (String) source.get("photoUrl"),
                (String) source.get("name"),
                (String) source.get("description"),
                (String) source.get("address"),
                (String) source.get("category"),
                rating,
                (String) source.get("priceRange"),
                followerCount,
                (Boolean) source.get("commercial"),
                (Boolean) source.get("nature"),
                (Boolean) source.get("publicSpace"),
                (Boolean) source.get("mobile"),
                (Boolean) source.get("residence"),
                tags
        );
    }
}
