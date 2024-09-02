package com.whereslist.api.person;

import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PersonElastichsearchRepository extends ElasticsearchRepository<PersonDocument, Long> {
}
