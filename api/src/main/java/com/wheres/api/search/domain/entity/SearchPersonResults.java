package com.wheres.api.search.domain.entity;

import java.util.List;

public record SearchPersonResults(
        List<SearchPersonResult> results,
        long totalHits
) {
}