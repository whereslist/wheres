package com.wheres.api.search.domain.entity;

import java.util.List;

public record SearchResults(
        List<SearchResult> results,
        long totalHits
) {
}
