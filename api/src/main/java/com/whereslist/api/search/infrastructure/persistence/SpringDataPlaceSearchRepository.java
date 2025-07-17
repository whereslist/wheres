package com.whereslist.api.search.infrastructure.persistence;

import com.whereslist.api.search.domain.entity.PlaceDocument;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;

public interface SpringDataPlaceSearchRepository extends ElasticsearchRepository<PlaceDocument, Long> {
}
