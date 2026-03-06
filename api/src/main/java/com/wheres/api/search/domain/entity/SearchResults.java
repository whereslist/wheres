package com.wheres.api.search.domain.entity;

import java.util.List;

public record SearchResults(
        List<SearchResult> results,
        long totalHits,
        boolean featured
) {
    public SearchResults(List<SearchResult> results, long totalHits) {
        this(results, totalHits, false);
    }
}
