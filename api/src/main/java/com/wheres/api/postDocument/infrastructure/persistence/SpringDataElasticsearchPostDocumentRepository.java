package com.wheres.api.postDocument.infrastructure.persistence;

import com.wheres.api.postDocument.domain.entity.PostDocument;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;

import java.util.UUID;

public interface SpringDataElasticsearchPostDocumentRepository
        extends ElasticsearchRepository<PostDocument, UUID> {
}
