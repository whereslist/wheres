package com.wheres.api.service.application.usecase;
import com.wheres.api.service.application.dto.ServiceListingFilter;
import com.wheres.api.service.domain.entity.Service;
import com.wheres.api.service.domain.repository.ServiceRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

@org.springframework.stereotype.Service
public class GetServicesByOwnerUseCase {

    private final ServiceRepository serviceRepository;

    public GetServicesByOwnerUseCase(ServiceRepository serviceRepository) {
        this.serviceRepository = serviceRepository;
    }

    public Page<Service> execute(String ownerAliasName, int page, int size) {
        return serviceRepository.findListedByOwnerAliasName(ownerAliasName, PageRequest.of(page, size));
    }

    public Page<Service> execute(String ownerAliasName, int page, int size, ServiceListingFilter filter) {
        return serviceRepository.findListedByOwnerAliasName(ownerAliasName, PageRequest.of(page, size), filter);
    }
}
