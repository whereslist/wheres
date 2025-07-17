package com.whereslist.api.search.infrastructure.persistence;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.Hit;
import com.whereslist.api.search.application.dto.DocumentResponseDTO;
import com.whereslist.api.search.application.dto.SearchResponseDTO;
import com.whereslist.api.search.domain.repository.SearchRepository;
import com.whereslist.api.shared.util.ElasticsearchUtil;
import org.springframework.stereotype.Repository;

import java.io.IOException;
import java.util.List;
import java.util.function.Supplier;
import java.util.stream.Collectors;

@Repository
public class ElasticsearchSearchRepository implements SearchRepository {

    private static final int PAGE_SIZE = 15;
    private static final List<String> DEFAULT_INDICES = List.of("persons", "places");

    private final ElasticsearchClient elasticsearchClient;

    public ElasticsearchSearchRepository(ElasticsearchClient elasticsearchClient) {
        this.elasticsearchClient = elasticsearchClient;
    }

    @Override
    public SearchResponseDTO search(String query, int page) throws IOException {
        if (isValidQuery(query)) {
            Supplier<Query> querySupplier = buildQuerySupplier(query);

            return searchAll(querySupplier, page, DEFAULT_INDICES, true);
        }
        return null;
    }

    private SearchResponseDTO searchAll(Supplier<Query> querySupplier, int page, List<String> indices, boolean isPageable) throws IOException {
        int from = calculateFrom(page, isPageable);
        long totalHits = 0;

        SearchResponse<DocumentResponseDTO> response = elasticsearchClient.search(s -> s
                        .index(indices)
                        .query(querySupplier.get())
                        .from(from)
                        .size(PAGE_SIZE),
                DocumentResponseDTO.class
        );

        if (response.hits().total() != null) {
            totalHits = response.hits().total().value();
        }

        return new SearchResponseDTO(response.hits().hits().stream()
                .map(Hit::source)
                .collect(Collectors.toList()), totalHits);
    }

    private Supplier<Query> buildQuerySupplier(String query) {
        if (query.startsWith("&")) {
            return ElasticsearchUtil.buildOptimizedMatchQuery(query, "alias");
        } else {
            return ElasticsearchUtil.buildOptimizedMultiMatchQuery(query, "name", "description");
        }
    }

    private boolean isValidQuery(String query) {
        return query != null && !query.trim().isEmpty();
    }

    private int calculateFrom(int page, boolean isPageable) {
        return isPageable ? page * PAGE_SIZE : 0;
    }

}
