package com.wheres.api.serviceProviderDocument.infrastructure.persistence;

import com.wheres.api.serviceProviderDocument.domain.entity.ServiceProviderDocument;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;

import java.util.UUID;

public interface SpringDataElasticsearchServiceProviderDocumentRepository
        extends ElasticsearchRepository<ServiceProviderDocument, UUID> {
}
