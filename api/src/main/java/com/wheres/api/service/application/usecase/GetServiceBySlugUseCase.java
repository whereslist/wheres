package com.wheres.api.service.application.usecase;

import com.wheres.api.service.domain.entity.Service;
import com.wheres.api.service.domain.repository.ServiceRepository;
import com.wheres.api.shared.exception.RecordNotFoundException;

@org.springframework.stereotype.Service
public class GetServiceBySlugUseCase {

    private final ServiceRepository serviceRepository;

    public GetServiceBySlugUseCase(ServiceRepository serviceRepository) {
        this.serviceRepository = serviceRepository;
    }

    public Service execute(String slug) {
        return serviceRepository.findBySlug(slug)
                .orElseThrow(() -> new RecordNotFoundException(slug));
    }
}
