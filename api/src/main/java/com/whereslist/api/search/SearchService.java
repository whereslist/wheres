package com.whereslist.api.search;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import co.elastic.clients.elasticsearch.core.search.Hit;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;
import java.util.stream.Collectors;

@Service
public class SearchService {

    private final ElasticsearchClient elasticsearchClient;

    public SearchService(ElasticsearchClient elasticsearchClient) {
        this.elasticsearchClient = elasticsearchClient;
    }

    public List<?> search(String query) throws IOException {
        Supplier<Query> supplier = createSupplierMultiMatchAutoSuggestion(query);

        return Collections.singletonList(elasticsearchClient.search(s -> s
                                .index("persons", "places")
                                .query(supplier.get()),
                        Object.class
                ).hits().hits().stream()
                .map(Hit::source)
                .collect(Collectors.toList()));
    }

    public static Supplier<Query> createSupplierMultiMatchAutoSuggestion(String partialString) {
        return () -> Query.of(q -> q.multiMatch(m -> m
                .query(partialString)
                .fields("name", "description", "alias")
                .analyzer("standard")));
    }
}
