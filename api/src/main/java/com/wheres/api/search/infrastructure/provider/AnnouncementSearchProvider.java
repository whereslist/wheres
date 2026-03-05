package com.wheres.api.search.infrastructure.provider;

import com.wheres.api.search.domain.entity.SearchResult;
import com.wheres.api.search.domain.provider.SearchProvider;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class AnnouncementSearchProvider implements SearchProvider<SearchResult> {

    private static final String INDEX_NAME = "announcements";

    @Override
    public String getIndexName() {
        return INDEX_NAME;
    }

    @Override
    public SearchResult mapToSearchResult(Map<String, Object> source) {
        if (source == null) return null;

        return SearchResult.forAnnouncement(
                INDEX_NAME,
                (String) source.get("slug"),
                (String) source.get("photoUrl"),
                (String) source.get("name"),
                (String) source.get("description"),
                (String) source.get("locationLabel"),
                (String) source.get("announcementType"),
                (String) source.get("status"),
                (String) source.get("expiresAt"),
                (String) source.get("createdAt")
        );
    }
}
