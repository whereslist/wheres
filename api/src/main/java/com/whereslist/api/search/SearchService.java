package com.whereslist.api.search;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import co.elastic.clients.elasticsearch.core.search.Hit;
import com.whereslist.api.person.PersonResponseDTO;
import com.whereslist.api.shared.util.ElasticsearchUtil;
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
                return searchAllOptimizedQuery("alias", query, page);
            } else {
                return searchAllOptimizedMultiMatchQuery(List.of("name", "description"), query, page);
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

    private List<PersonResponseDTO> searchPersons(Supplier<Query> supplier, int page) throws IOException {

        int pageSize = 14;
        int from = (page - 1) * pageSize;

        return elasticsearchClient.search(s -> s
                                .index("persons")
                                .query(supplier.get())
                                .from(from)
                                .size(pageSize),
                        PersonResponseDTO.class
                ).hits().hits().stream()
                .map(Hit::source)
                .collect(Collectors.toList());
    }

    private List<DocumentResponseDTO> searchAllOptimizedQuery(String field, String query, int page) throws IOException {
        return searchAll(ElasticsearchUtil.buildOptimizedMatchQuery(field, query), page);
    }

    private List<DocumentResponseDTO> searchAllOptimizedMultiMatchQuery(List<String> fields, String query, int page) throws IOException {
        return searchAll(ElasticsearchUtil.buildOptimizedMultiMatchQuery(fields, query), page);
    }

    private List<DocumentResponseDTO> searchAllWithAutoSuggestion(String field, String query, int page) throws IOException {
        return searchAll(ElasticsearchUtil.buildMatchQuery(field, query), page);
    }

    private List<DocumentResponseDTO> searchAllWithAutoSuggestion(String query, int page) throws IOException {
        return searchAll(ElasticsearchUtil.buildMultiMatchQuery(query), page);
    }

}
