package com.whereslist.api.search;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import co.elastic.clients.elasticsearch.core.search.Hit;
import com.whereslist.api.shared.util.ElasticsearchUtil;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import java.util.stream.Collectors;

@Service
public class SearchService {

    private static final int PAGE_SIZE = 14;
    private static final List<String> DEFAULT_INDICES = List.of("persons", "places");

    private final ElasticsearchClient elasticsearchClient;

    public SearchService(ElasticsearchClient elasticsearchClient) {
        this.elasticsearchClient = elasticsearchClient;
    }

    public List<DocumentResponseDTO> search(String query, int page) throws IOException {
        if (isValidQuery(query)) {
            Supplier<Query> querySupplier = buildQuerySupplier(query);
            return searchAll(querySupplier, page, DEFAULT_INDICES, true);
        }
        return new ArrayList<>(0);
    }

    private List<DocumentResponseDTO> searchAll(Supplier<Query> querySupplier, int page, List<String> indices, boolean isPageable) throws IOException {
        int from = calculateFrom(page, isPageable);

        return elasticsearchClient.search(s -> s
                                .index(indices)
                                .query(querySupplier.get())
                                .from(from)
                                .size(PAGE_SIZE),
                        DocumentResponseDTO.class
                ).hits().hits().stream()
                .map(Hit::source)
                .collect(Collectors.toList());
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
        return isPageable ? (page - 1) * PAGE_SIZE : 0;
    }

}
