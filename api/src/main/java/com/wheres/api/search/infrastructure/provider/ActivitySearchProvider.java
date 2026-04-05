package com.wheres.api.search.infrastructure.provider;

import com.wheres.api.search.domain.entity.SearchResult;
import com.wheres.api.search.domain.provider.SearchProvider;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Map;
import java.util.List;

@Component
public class ActivitySearchProvider implements SearchProvider<SearchResult> {

    private static final String INDEX_NAME = "activities";

    @Override
    public String getIndexName() {
        return INDEX_NAME;
    }

    @Override
    public SearchResult mapToSearchResult(Map<String, Object> source) {
        if (source == null) return null;

        @SuppressWarnings("unchecked")
        var tags = (List<String>) source.get("tags");

        return SearchResult.forActivity(
            (String) source.get("slug"),
            (String) source.get("photoUrl"),
            (String) source.get("name"),
            (String) source.get("description"),
            toIsoDateTime(source.get("nextOccurrence")),
            (String) source.get("placeName"),
            (String) source.get("address"),
            tags
        );
    }

    private String toIsoDateTime(Object value) {
        if (value == null) {
            return null;
        }

        if (value instanceof Number number) {
            return Instant.ofEpochMilli(number.longValue()).toString();
        }

        String asString = value.toString();
        try {
            long epochMillis = Long.parseLong(asString);
            return Instant.ofEpochMilli(epochMillis).toString();
        } catch (NumberFormatException ignored) {
            return asString;
        }
    }
}
