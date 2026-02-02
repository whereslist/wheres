package com.wheres.api.placeDocument.infrastructure.infrastructure.persistence;

import com.wheres.api.placeDocument.domain.entity.PlaceDocument;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;

import java.util.UUID;

public interface SpringDataElasticsearchPlaceDocumentRepository extends ElasticsearchRepository<PlaceDocument, UUID> {
}
