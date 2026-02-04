package com.wheres.api.search.infrastructure.provider;

import com.wheres.api.search.domain.entity.SearchResult;
import com.wheres.api.search.domain.provider.SearchProvider;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class PersonSearchProvider implements SearchProvider<SearchResult> {

    private static final String INDEX_NAME = "persons";

    @Override
    public String getIndexName() {
        return INDEX_NAME;
    }

    @Override
    public SearchResult mapToSearchResult(Map<String, Object> source) {
        if (source == null) return null;

        Long followerCount = null;
        Object followerCountObj = source.get("followerCount");
        if (followerCountObj instanceof Number) {
            followerCount = ((Number) followerCountObj).longValue();
        }

        Long followingCount = null;
        Object followingCountObj = source.get("followingCount");
        if (followingCountObj instanceof Number) {
            followingCount = ((Number) followingCountObj).longValue();
        }

        return SearchResult.forPerson(
                (String) source.get("type"),
                (String) source.get("aliasName"),
                (String) source.get("photoUrl"),
                (String) source.get("name"),
                (String) source.get("description"),
                followerCount,
                followingCount
        );
    }
}
