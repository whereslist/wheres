package com.whereslist.api.place.elastic;

import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PlaceElasticsearchRepository extends ElasticsearchRepository<PlaceDocument, Long> {
}
