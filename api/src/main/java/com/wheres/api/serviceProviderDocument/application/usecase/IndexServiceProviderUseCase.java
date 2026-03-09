package com.wheres.api.serviceProviderDocument.application.usecase;

import com.wheres.api.serviceProviderDocument.domain.repository.ServiceProviderDocumentRepository;
import com.wheres.api.serviceProvider.domain.entity.ServiceProvider;
import com.wheres.api.service.domain.repository.ServiceRepository;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class IndexServiceProviderUseCase {

    private final ServiceProviderDocumentRepository documentRepository;
    private final ServiceRepository serviceRepository;

    public IndexServiceProviderUseCase(ServiceProviderDocumentRepository documentRepository,
                                            ServiceRepository serviceRepository) {
        this.documentRepository = documentRepository;
        this.serviceRepository = serviceRepository;
    }

    public void execute(ServiceProvider profile) {
        List<com.wheres.api.service.domain.entity.Service> services = serviceRepository.findAllByOwnerAliasName(profile.getAliasName());
        documentRepository.save(profile, services);
    }
}
