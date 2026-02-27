package com.wheres.api.serviceDocument.domain.repository;

import com.wheres.api.service.domain.entity.Service;

import java.util.UUID;

public interface ServiceDocumentRepository {
    void save(Service service);
    void delete(UUID serviceId);
}
