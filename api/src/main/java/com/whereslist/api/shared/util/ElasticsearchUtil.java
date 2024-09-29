package com.whereslist.api.shared.util;

import co.elastic.clients.elasticsearch._types.query_dsl.MatchQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import co.elastic.clients.elasticsearch._types.query_dsl.TextQueryType;

import java.util.Arrays;
import java.util.List;
import java.util.function.Supplier;

public class ElasticsearchUtil {

    public static Supplier<Query> buildOptimizedMatchQuery(String partialString, String field) {
        return () -> Query.of(q -> q.bool(b -> b
                .should(s -> s.match(m -> m
                        .field(field)
                        .query(partialString)
                        .boost(5.0F)))
                .should(s -> s.fuzzy(f -> f
                        .field(field)
                        .value(partialString)
                        .fuzziness("AUTO")
                        .boost(3.0F)))
                .should(s -> s.matchPhrasePrefix(mp -> mp
                        .field(field)
                        .query(partialString)
                        .boost(2.0F)))
                .should(s -> s.prefix(p -> p
                        .field(field)
                        .value(partialString)
                        .boost(1.5F)))
                .should(s -> s.wildcard(w -> w
                        .field(field)
                        .value("*" + partialString + "*")
                        .boost(1.0F)))
                .minimumShouldMatch("1")
        ));
    }

    public static Supplier<Query> buildOptimizedMultiMatchQuery(String partialString, String... fields) {
        List<String> fieldsList = Arrays.asList(fields);

        return () -> Query.of(q -> q.bool(b -> b
                .should(s -> s.multiMatch(mm -> mm
                        .fields(fieldsList)
                        .query(partialString)
                        .type(TextQueryType.BestFields)
                        .boost(5.0F)))
                .should(s -> s.multiMatch(mm -> mm
                        .fields(fieldsList)
                        .query(partialString)
                        .fuzziness("AUTO")
                        .boost(3.0F)))
                .should(s -> s.multiMatch(mm -> mm
                        .fields(fieldsList)
                        .query(partialString)
                        .type(TextQueryType.PhrasePrefix)
                        .boost(2.0F)))
                .should(s -> s.multiMatch(mm -> mm
                        .fields(fieldsList)
                        .query(partialString)
                        .type(TextQueryType.Phrase)
                        .boost(1.5F)))
                .should(s -> s.multiMatch(mm -> mm
                        .fields(fieldsList)
                        .query("*" + partialString + "*")
                        .boost(1.0F)))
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
