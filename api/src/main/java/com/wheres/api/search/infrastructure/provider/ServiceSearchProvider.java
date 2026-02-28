package com.wheres.api.search.infrastructure.provider;

import com.wheres.api.search.domain.entity.SearchResult;
import com.wheres.api.search.domain.provider.SearchProvider;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class ServiceSearchProvider implements SearchProvider<SearchResult> {

    private static final String INDEX_NAME = "services";

    @Override
    public String getIndexName() {
        return INDEX_NAME;
    }

    @Override
    public SearchResult mapToSearchResult(Map<String, Object> source) {
        if (source == null) return null;

        Double price = null;
        Object priceObj = source.get("price");
        if (priceObj instanceof Number) {
            price = ((Number) priceObj).doubleValue();
        }

        Boolean isRemote = null;
        Object isRemoteObj = source.get("remote"); // Lombok strips "is" prefix → stored as "remote" in ES
        if (isRemoteObj instanceof Boolean) {
            isRemote = (Boolean) isRemoteObj;
        }

        return SearchResult.forService(
                INDEX_NAME,
                (String) source.get("slug"),
                (String) source.get("photoUrl"),
                (String) source.get("name"),
                (String) source.get("description"),
                (String) source.get("locationLabel"),
                price,
                (String) source.get("priceUnit"),
                (String) source.get("status"),
                isRemote
        );
    }
}
