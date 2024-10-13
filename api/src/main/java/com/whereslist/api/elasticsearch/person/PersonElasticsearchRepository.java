package com.whereslist.api.elasticsearch.person;

import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PersonElasticsearchRepository extends ElasticsearchRepository<PersonDocument, Long> {
}
