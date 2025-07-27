package com.wheres.api.search.infrastructure.persistence;

import com.wheres.api.search.domain.entity.PlaceDocument;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;

public interface SpringDataElasticsearchPlaceRepository extends ElasticsearchRepository<PlaceDocument, Long> {
}
