package com.whereslist.api.search;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.analysis.TokenChar;
import co.elastic.clients.elasticsearch.indices.CreateIndexRequest;
import co.elastic.clients.elasticsearch.indices.CreateIndexResponse;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;

import java.io.IOException;

@Service
public class ElasticsearchIndexService {

    private final ElasticsearchClient elasticsearchClient;

    public ElasticsearchIndexService(ElasticsearchClient elasticsearchClient) {
        this.elasticsearchClient = elasticsearchClient;
    }


    public void init() throws IOException {
        createIndexWithNgramAnalyzer("persons");
        createIndexWithNgramAnalyzer("places");
    }

    public void createIndexWithNgramAnalyzer(String index) throws IOException {

        if (elasticsearchClient.indices().exists(e -> e.index("persons")).value()){
            elasticsearchClient.indices().delete(d -> d.index("persons"));
            System.out.println("Existing index deleted.");
        }

        if (elasticsearchClient.indices().exists(e -> e.index("places")).value()){
            elasticsearchClient.indices().delete(d -> d.index("places"));
            System.out.println("Existing index deleted.");
        }

        CreateIndexRequest request = new CreateIndexRequest.Builder()
                .index(index)
                .settings(s -> s
                        .maxNgramDiff(20)
                        .analysis(a -> a
                                .tokenizer("ngram", f -> f
                                        .definition(d -> d
                                                .ngram(n -> n
                                                        .minGram(3)
                                                        .maxGram(20)
                                                        .tokenChars(TokenChar.Letter, TokenChar.Digit)
                                                )
                                        )
                                )
                                .analyzer("ngram_analyzer", an -> an
                                        .custom(c -> c
                                                .tokenizer("standard")
                                                .filter("lowercase", "ngram")
                                        )
                                )
                        )
                )
                .mappings(m -> m
                        .properties("alias", p -> p
                                .text(t -> t
                                        .analyzer("ngram_analyzer")
                                        .searchAnalyzer("standard")
                                )
                        )
                        .properties("name", p -> p
                                .text(t -> t
                                        .analyzer("ngram_analyzer")
                                        .searchAnalyzer("standard")
                                )
                        )
                        .properties("description", p -> p
                                .text(t -> t
                                        .analyzer("ngram_analyzer")
                                        .searchAnalyzer("standard")
                                )
                        )
                )
                .build();

        CreateIndexResponse response = elasticsearchClient.indices().create(request);

        if (response.acknowledged()) {
            System.out.println("Index created.");
        } else {
            System.out.println("Failed to create index.");
        }
    }
}
