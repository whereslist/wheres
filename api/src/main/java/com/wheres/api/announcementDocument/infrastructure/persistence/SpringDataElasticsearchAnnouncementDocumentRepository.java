package com.wheres.api.announcementDocument.infrastructure.persistence;

import com.wheres.api.announcementDocument.domain.entity.AnnouncementDocument;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;

import java.util.UUID;

public interface SpringDataElasticsearchAnnouncementDocumentRepository
        extends ElasticsearchRepository<AnnouncementDocument, UUID> {
}
