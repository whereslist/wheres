package com.wheres.api.personDocument.infrastructure.persistence;

import com.wheres.api.personDocument.domain.entity.PersonDocument;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;

public interface SpringDataElasticsearchPersonDocumentRepository extends ElasticsearchRepository<PersonDocument, Long> {
}
