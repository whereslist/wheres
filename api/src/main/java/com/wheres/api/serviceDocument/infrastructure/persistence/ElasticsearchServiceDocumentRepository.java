package com.wheres.api.serviceDocument.infrastructure.persistence;

import com.wheres.api.service.domain.entity.Service;
import com.wheres.api.serviceDocument.domain.repository.ServiceDocumentRepository;
import com.wheres.api.serviceDocument.infrastructure.mapper.ServiceDocumentMapper;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public class ElasticsearchServiceDocumentRepository implements ServiceDocumentRepository {

    private final SpringDataElasticsearchServiceDocumentRepository springDataRepo;
    private final ServiceDocumentMapper serviceDocumentMapper;

    public ElasticsearchServiceDocumentRepository(
            SpringDataElasticsearchServiceDocumentRepository springDataRepo,
            ServiceDocumentMapper serviceDocumentMapper) {
        this.springDataRepo = springDataRepo;
        this.serviceDocumentMapper = serviceDocumentMapper;
    }

    @Override
    public void save(Service service) {
        springDataRepo.save(serviceDocumentMapper.toDocument(service));
    }

    @Override
    public void delete(UUID serviceId) {
        springDataRepo.deleteById(serviceId);
    }
}
