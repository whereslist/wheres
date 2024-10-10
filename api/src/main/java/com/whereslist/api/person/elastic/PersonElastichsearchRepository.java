package com.whereslist.api.person.elastic;

import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PersonElastichsearchRepository extends ElasticsearchRepository<PersonDocument, Long> {
}
