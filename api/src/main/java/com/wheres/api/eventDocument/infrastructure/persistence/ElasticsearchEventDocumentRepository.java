package com.wheres.api.eventDocument.infrastructure.persistence;

import com.wheres.api.event.domain.entity.Event;
import com.wheres.api.eventDocument.domain.repository.EventDocumentRepository;
import com.wheres.api.eventDocument.infrastructure.mapper.EventDocumentMapper;
import org.springframework.stereotype.Repository;

import java.util.UUID;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;
import com.wheres.api.eventDocument.domain.entity.EventDocument;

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
    public void save(Event event) {
        springDataElasticsearchEventDocumentRepository.save(eventDocumentMapper.toDocument(event));
    }

    @Override
    public void saveAll(Iterable<Event> events) {
        List<EventDocument> docs = StreamSupport.stream(events.spliterator(), false)
                .map(eventDocumentMapper::toDocument)
                .collect(Collectors.toList());
        springDataElasticsearchEventDocumentRepository.saveAll(docs);
    }

    @Override
    public void delete(UUID eventId) {
        springDataElasticsearchEventDocumentRepository.deleteById(eventId);
    }
}
