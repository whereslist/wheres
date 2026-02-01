package com.wheres.api.eventDocument.infrastructure.persistence;

import com.wheres.api.eventDocument.domain.entity.EventDocument;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;

import java.util.UUID;

public interface SpringDataElasticsearchEventDocumentRepository extends ElasticsearchRepository<EventDocument, UUID> {
}
