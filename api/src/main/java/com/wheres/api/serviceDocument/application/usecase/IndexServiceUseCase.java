package com.wheres.api.serviceDocument.application.usecase;

import com.wheres.api.service.domain.entity.Service;
import com.wheres.api.serviceDocument.domain.repository.ServiceDocumentRepository;

@org.springframework.stereotype.Service
public class IndexServiceUseCase {

    private final ServiceDocumentRepository serviceDocumentRepository;

    public IndexServiceUseCase(ServiceDocumentRepository serviceDocumentRepository) {
        this.serviceDocumentRepository = serviceDocumentRepository;
    }

    public void execute(Service service) {
        serviceDocumentRepository.save(service);
    }
}
