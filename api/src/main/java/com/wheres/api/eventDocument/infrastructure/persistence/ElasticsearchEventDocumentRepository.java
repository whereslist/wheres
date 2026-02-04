package com.wheres.api.eventDocument.infrastructure.persistence;

import com.wheres.api.event.domain.entity.Event;
import com.wheres.api.eventDocument.domain.repository.EventDocumentRepository;
import com.wheres.api.eventDocument.infrastructure.mapper.EventDocumentMapper;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public class ElasticsearchEventDocumentRepository implements EventDocumentRepository {

    private final SpringDataElasticsearchEventDocumentRepository springDataElasticsearchEventDocumentRepository;
    private final EventDocumentMapper eventDocumentMapper;

    public ElasticsearchEventDocumentRepository(SpringDataElasticsearchEventDocumentRepository springDataElasticsearchEventDocumentRepository,
                                                EventDocumentMapper eventDocumentMapper) {
        this.springDataElasticsearchEventDocumentRepository = springDataElasticsearchEventDocumentRepository;
        this.eventDocumentMapper = eventDocumentMapper;
    }

    @Override
    public void save(Event event, Long followerCount) {
        springDataElasticsearchEventDocumentRepository.save(eventDocumentMapper.toDocument(event, followerCount));
    }

    @Override
    public void delete(UUID eventId) {
        springDataElasticsearchEventDocumentRepository.deleteById(eventId);
    }
}
