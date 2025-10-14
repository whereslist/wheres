package com.wheres.api.search.infrastructure.provider;

import com.wheres.api.search.domain.provider.SearchProvider;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class SearchProviderRegistry {

    private final List<SearchProvider> providers;
    private Map<String, SearchProvider> providerMap;

    public SearchProviderRegistry(List<SearchProvider> providers) {
        this.providers = providers;
    }

    @PostConstruct
    public void init() {
        this.providerMap = providers.stream()
                .collect(Collectors.toMap(SearchProvider::getIndexName, Function.identity()));
    }

    /**
     * Finds the appropriate provider for a given index name.
     *
     * @param indexName the index name of the Elasticsearch hit.
     * @return the corresponding SearchProvider, if present.
     */
    public Optional<SearchProvider> getProviderForIndex(String indexName) {
        return Optional.ofNullable(providerMap.get(indexName));
    }
}