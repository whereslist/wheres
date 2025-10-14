package com.wheres.api.search.domain.entity;

import java.util.List;

public record SearchPlacesResults(
        List<SearchPlaceResult> results,
        long totalHits
) {
}
