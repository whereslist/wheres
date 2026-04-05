package com.wheres.api.activityDocument.infrastructure.persistence;

import com.wheres.api.activityDocument.domain.entity.ActivityDocument;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;

import java.util.UUID;

public interface SpringDataElasticsearchActivityDocumentRepository extends ElasticsearchRepository<ActivityDocument, UUID> {
}
