package com.whereslist.api.shared.util;

import co.elastic.clients.elasticsearch._types.query_dsl.MatchQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import co.elastic.clients.elasticsearch._types.query_dsl.TermQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.TextQueryType;

import java.util.function.Supplier;

public class ElasticsearchUtil {

    /**
     * Creates a {@link Supplier} that provides an Elasticsearch {@link Query}
     * to perform an exact and fuzzy search for the field.
     *
     * <p>This method first prioritizes an exact match for the field, using a {@link TermQuery}.
     * It then performs a fuzzy match for the same field. Exact matches are given a higher boost
     * to ensure they appear first in the search results.</p>
     *
     * @param partialString the string to search for
     * @return a {@link Supplier} that returns an Elasticsearch {@link Query} configured for exact and fuzzy matching
     */
    public static Supplier<Query> buildExactAndFuzzyQuery(String field, String partialString) {
        return () -> Query.of(q -> q.bool(b -> b
                .should(s -> s
                        .term(t -> t
                                .field(field)
                                .value(partialString)
                                .boost(3.0F)))
                .should(s -> s
                        .fuzzy(f -> f
                                .field(field)
                                .value(partialString)
                                .fuzziness("AUTO")))
                .minimumShouldMatch("1")));
    }

    public static Supplier<Query> buildAliasRankedMatchQuery(String partialString) {
        return () -> Query.of(q -> q.bool(b -> b
                .should(s -> s
                        .term(t -> t
                                .field("alias")
                                .value(partialString)
                                .boost(3.0F)))
                .should(s -> s
                        .wildcard(w -> w
                                .field("alias")
                                .value(partialString + "*")
                                .boost(2.0F)))
                .should(s -> s
                        .fuzzy(f -> f
                                .field("alias")
                                .value(partialString)
                                .fuzziness("AUTO")))
                .minimumShouldMatch("1")
        ));
    }

    /**
     * Creates a {@link Supplier} that provides an Elasticsearch {@link Query}
     * that combines both exact and fuzzy multi-match search.
     *
     * <p>The query searches for the given partial string in the "name" and "description"
     * fields. The first part of the query prioritizes exact matches using a multi-match query
     * with the {@link TextQueryType#BestFields}. The second part of the query performs a fuzzy search
     * across the same fields to capture less precise matches. Exact matches are prioritized over fuzzy
     * results.</p>
     *
     * @param partialString the partial string to search for
     * @return a {@link Supplier} that provides an Elasticsearch {@link Query} for both exact and fuzzy matching
     */
    public static Supplier<Query> buildExactAndFuzzyMultiMatchQuery(String partialString) {
        return () -> Query.of(q -> q.bool(b -> b
                .should(s -> s
                        .multiMatch(m -> m
                                .query(partialString)
                                .fields("name^3", "description")
                                .type(TextQueryType.BestFields)))
                .should(s -> s
                        .multiMatch(m -> m
                                .query(partialString)
                                .fields("name^3", "description")
                                .fuzziness("AUTO")
                                .type(TextQueryType.BestFields)))
                .minimumShouldMatch("1")
        ));
    }

    /**
     * Creates a {@link Supplier} that provides an Elasticsearch {@link Query}
     * for matching a field using the "standard" analyzer.
     *
     * <p>This method performs an exact match search on the field using a simple {@link MatchQuery}.
     * It can be used in scenarios where the user is searching by a field (e.g., username) and expects to
     * find exact matches.</p>
     *
     * @param partialString the string to search for
     * @return a {@link Supplier} that returns an Elasticsearch {@link Query} configured for field matching
     */
    public static Supplier<Query> buildMatchQuery(String field, String partialString) {
        return () -> Query.of(q -> q.match(m -> m
                .query(partialString)
                .field(field)
                .analyzer("standard")));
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
    public static Supplier<Query> buildMultiMatchQuery(String partialString) {
        return () -> Query.of(q -> q.multiMatch(m -> m
                .query(partialString)
                .fields("name", "description")
                .analyzer("standard")));
    }

}
