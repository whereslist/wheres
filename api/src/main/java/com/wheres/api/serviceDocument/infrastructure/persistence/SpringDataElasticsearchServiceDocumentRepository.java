package com.wheres.api.serviceDocument.infrastructure.persistence;

import com.wheres.api.serviceDocument.domain.entity.ServiceDocument;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;

import java.util.UUID;

public interface SpringDataElasticsearchServiceDocumentRepository
        extends ElasticsearchRepository<ServiceDocument, UUID> {
}
