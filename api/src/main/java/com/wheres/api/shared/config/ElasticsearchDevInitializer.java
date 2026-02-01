package com.wheres.api.shared.config;

import com.wheres.api.event.domain.entity.Event;
import com.wheres.api.event.domain.repository.EventRepository;
import com.wheres.api.eventDocument.domain.repository.EventDocumentRepository;
import com.wheres.api.person.domain.entity.Person;
import com.wheres.api.person.domain.repository.PersonRepository;
import com.wheres.api.personDocument.domain.repository.PersonDocumentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.Profile;
import org.springframework.context.event.EventListener;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.IndexOperations;
import org.springframework.data.elasticsearch.core.mapping.ElasticsearchPersistentEntity;
import org.springframework.data.elasticsearch.core.mapping.ElasticsearchPersistentProperty;
import org.springframework.data.mapping.context.MappingContext;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Profile("dev")
public class ElasticsearchDevInitializer {

    private static final Logger logger = LoggerFactory.getLogger(ElasticsearchDevInitializer.class);

    private final ElasticsearchOperations elasticsearchOperations;
    private final MappingContext<? extends ElasticsearchPersistentEntity<?>, ElasticsearchPersistentProperty> mappingContext;
    private final PersonRepository personRepository;
    private final PersonDocumentRepository personDocumentRepository;
    private final EventRepository eventRepository;
    private final EventDocumentRepository eventDocumentRepository;

    public ElasticsearchDevInitializer(ElasticsearchOperations elasticsearchOperations,
                                       PersonRepository personRepository,
                                       PersonDocumentRepository personDocumentRepository,
                                       EventRepository eventRepository,
                                       EventDocumentRepository eventDocumentRepository) {
        this.elasticsearchOperations = elasticsearchOperations;
        this.mappingContext = elasticsearchOperations.getElasticsearchConverter().getMappingContext();
        this.personRepository = personRepository;
        this.personDocumentRepository = personDocumentRepository;
        this.eventRepository = eventRepository;
        this.eventDocumentRepository = eventDocumentRepository;
    }

    @EventListener(ApplicationReadyEvent.class)
    @Order(Ordered.LOWEST_PRECEDENCE)
    public void runAfterStartup() {
        recreateIndices();
        synchronizeData();
    }

    private void recreateIndices() {
        logger.warn("Recreating all Elasticsearch indices in dev");

        mappingContext.getPersistentEntities().forEach(entity -> {
            Class<?> entityType = entity.getType();
            IndexOperations indexOps = elasticsearchOperations.indexOps(entityType);
            String indexName = indexOps.getIndexCoordinates().getIndexName();
            if (indexOps.exists()) {
                logger.info("Deleting existing index: {}", indexName);
                indexOps.delete();
            }
            logger.info("Creating new index: {}", indexName);
            indexOps.createWithMapping();
            logger.info("Index '{}' recreated successfully.", indexName);
        });
        logger.info("Index recreation process completed.");
    }

    private void synchronizeData() {
        logger.info("Starting data synchronization for Elasticsearch");

        List<Person> peopleFromDb = personRepository.findAll();
        if (!peopleFromDb.isEmpty()) {
            personDocumentRepository.saveAll(peopleFromDb);
            logger.info("{} Person entities were synchronized to Elasticsearch.", peopleFromDb.size());
        }

        List<Event> eventsFromDb = eventRepository.findAllActiveEvents();
        if (!eventsFromDb.isEmpty()) {
            eventsFromDb.forEach(eventDocumentRepository::save);
            logger.info("{} Event entities were synchronized to Elasticsearch.", eventsFromDb.size());
        }

        logger.info("Data synchronization for Elasticsearch completed.");
    }
}
