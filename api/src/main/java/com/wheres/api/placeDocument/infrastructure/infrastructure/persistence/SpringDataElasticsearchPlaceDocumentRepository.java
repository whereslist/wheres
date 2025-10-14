package com.wheres.api.placeDocument.infrastructure.infrastructure.persistence;

import com.wheres.api.placeDocument.domain.entity.PlaceDocument;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;

public interface SpringDataElasticsearchPlaceDocumentRepository extends ElasticsearchRepository<PlaceDocument, Long> {
}
