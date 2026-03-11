package com.wheres.api.search.domain.entity;

import java.util.List;

public record SearchEventsResults(
        List<SearchEventResult> results,
        long totalHits
) {
}
