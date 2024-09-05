package com.whereslist.api.search;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import co.elastic.clients.elasticsearch.core.search.Hit;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import java.util.stream.Collectors;

@Service
public class SearchService {

    private final ElasticsearchClient elasticsearchClient;

    public SearchService(ElasticsearchClient elasticsearchClient) {
        this.elasticsearchClient = elasticsearchClient;
    }

    public List<DocumentResponseDTO> search(String query, int page) throws IOException {
        if (query != null && !query.trim().isEmpty()) {
            if (query.startsWith("&")) {
                return searchAllByAliasWithAutoSuggestion(query, page);
            } else {
                return searchAllCompleteWithAutoSuggestion(query, page);
            }
        }
        return new ArrayList<>(0);
    }

    private List<DocumentResponseDTO> searchAll(Supplier<Query> supplier, int page) throws IOException {

        int pageSize = 14;
        int from = (page - 1) * pageSize;

        return elasticsearchClient.search(s -> s
                                .index("persons", "places")
                                .query(supplier.get())
                                .from(from)
                                .size(pageSize),
                        DocumentResponseDTO.class
                ).hits().hits().stream()
                .map(Hit::source)
                .collect(Collectors.toList());
    }

    private List<DocumentResponseDTO> searchAllByAliasWithAutoSuggestion(String query, int page) throws IOException {
        return searchAll(createSupplierAliasMatchAutoSuggestion(query), page);
    }

    private List<DocumentResponseDTO> searchAllCompleteWithAutoSuggestion(String query, int page) throws IOException {
        return searchAll(createSupplierMultiMatchAutoSuggestion(query), page);
    }

    /**
     * Creates a {@link Supplier} that provides an Elasticsearch {@link Query}
     * for multi-match auto-suggestion. The query searches for the given partial string
     * across multiple fields using the "standard" analyzer.
     *
     * <p>This method is designed to facilitate auto-suggestions by searching
     * across the "name", "description", and "alias" fields. The resulting query
     * can be used to match documents that contain the specified partial string
     * in any of these fields.</p>
     *
     * @param partialString the partial string to search for across the specified fields
     * @return a {@link Supplier} that returns an Elasticsearch {@link Query}
     * configured for multi-match auto-suggestion
     */
    public static Supplier<Query> createSupplierMultiMatchAutoSuggestion(String partialString) {
        return () -> Query.of(q -> q.multiMatch(m -> m
                .query(partialString)
                .fields("name", "description", "alias")
                .analyzer("standard")));
    }

    public static Supplier<Query> createSupplierAliasMatchAutoSuggestion(String partialString) {
        return () -> Query.of(q -> q.match(m -> m
                .query(partialString)
                .field("alias")
                .analyzer("standard")));
    }

}
