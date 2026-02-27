package com.wheres.api.service.application.usecase;

import com.wheres.api.service.domain.entity.Service;
import com.wheres.api.service.domain.repository.ServiceRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

@org.springframework.stereotype.Service
public class SearchServicesUseCase {

    private final ServiceRepository serviceRepository;

    public SearchServicesUseCase(ServiceRepository serviceRepository) {
        this.serviceRepository = serviceRepository;
    }

    public Page<Service> execute(String query, int page, int size) {
        if (query == null || query.isBlank()) {
            return serviceRepository.findAllActive(PageRequest.of(page, size));
        }
        return serviceRepository.findAllActiveByQuery(query, PageRequest.of(page, size));
    }
}
