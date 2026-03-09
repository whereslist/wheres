package com.wheres.api.serviceProviderDocument.infrastructure.persistence;

import com.wheres.api.serviceProviderDocument.domain.repository.ServiceProviderDocumentRepository;
import com.wheres.api.serviceProviderDocument.infrastructure.mapper.ServiceProviderDocumentMapper;
import com.wheres.api.serviceProvider.domain.entity.ServiceProvider;
import com.wheres.api.service.domain.entity.Service;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class ElasticsearchServiceProviderDocumentRepository implements ServiceProviderDocumentRepository {

    private final SpringDataElasticsearchServiceProviderDocumentRepository springDataRepository;
    private final ServiceProviderDocumentMapper mapper;

    public ElasticsearchServiceProviderDocumentRepository(
            SpringDataElasticsearchServiceProviderDocumentRepository springDataRepository,
            ServiceProviderDocumentMapper mapper) {
        this.springDataRepository = springDataRepository;
        this.mapper = mapper;
    }

    @Override
    public void save(ServiceProvider profile, List<Service> services) {
        springDataRepository.save(mapper.toDocument(profile, services));
    }
}
