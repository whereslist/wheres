package com.wheres.api.serviceProviderDocument.domain.repository;

import com.wheres.api.serviceProvider.domain.entity.ServiceProvider;
import com.wheres.api.service.domain.entity.Service;

import java.util.List;

public interface ServiceProviderDocumentRepository {
    void save(ServiceProvider profile, List<Service> services);
}
