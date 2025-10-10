package com.wheres.api.shared.config;

import com.wheres.api.person.domain.entity.Person;
import com.wheres.api.person.domain.repository.PersonRepository;
import com.wheres.api.search.domain.repository.PersonSearchRepository;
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
    private final PersonSearchRepository personSearchRepository;

    public ElasticsearchDevInitializer(ElasticsearchOperations elasticsearchOperations,
                                       PersonRepository personRepository,
                                       PersonSearchRepository personSearchRepository) {
        this.elasticsearchOperations = elasticsearchOperations;
        this.mappingContext = elasticsearchOperations.getElasticsearchConverter().getMappingContext();
        this.personRepository = personRepository;
        this.personSearchRepository = personSearchRepository;
    }

    @EventListener(ApplicationReadyEvent.class)
    @Order(Ordered.LOWEST_PRECEDENCE)
    public void runAfterStartup() {
        recreateIndices();
        synchronizeData();
    }

    private void recreateIndices() {
        logger.warn("===================================================================");
        logger.warn("== MODO DEV ATIVO: RECRIANDO TODOS OS ÍNDICES DO ELASTICSEARCH ==");
        logger.warn("===================================================================");

        mappingContext.getPersistentEntities().forEach(entity -> {
            Class<?> entityType = entity.getType();
            IndexOperations indexOps = elasticsearchOperations.indexOps(entityType);
            String indexName = indexOps.getIndexCoordinates().getIndexName();
            if (indexOps.exists()) {
                logger.info("Deletando índice existente: {}", indexName);
                indexOps.delete();
            }
            logger.info("Criando novo índice: {}", indexName);
            indexOps.createWithMapping(); // createWithMapping é um atalho para create() e putMapping()
            logger.info("Índice '{}' recriado com sucesso.", indexName);
        });
        logger.info("Processo de recriação de índices finalizado.");
    }

    private void synchronizeData() {
        logger.info("===================================================================");
        logger.info("== INICIANDO SINCRONIZAÇÃO DE DADOS PARA O ELASTICSEARCH ==");
        logger.info("===================================================================");

        List<Person> peopleFromDb = personRepository.findAll();
        if (!peopleFromDb.isEmpty()) {
            personSearchRepository.saveAll(peopleFromDb);
            logger.info("{} entidades 'Person' foram sincronizadas para o Elasticsearch.", peopleFromDb.size());
        }

        logger.info("Sincronização de dados para o Elasticsearch finalizada.");
    }
}
