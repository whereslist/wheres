package com.wheres.api.productDocument.infrastructure.persistence;

import com.wheres.api.productDocument.domain.entity.ProductDocument;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;

import java.util.UUID;

public interface SpringDataElasticsearchProductDocumentRepository
        extends ElasticsearchRepository<ProductDocument, UUID> {
}
