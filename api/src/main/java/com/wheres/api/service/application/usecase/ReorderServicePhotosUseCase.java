package com.wheres.api.service.application.usecase;

import com.wheres.api.account.domain.gateway.AccountGateway;
import com.wheres.api.service.domain.entity.Service;
import com.wheres.api.service.domain.event.ServiceSavedEvent;
import com.wheres.api.service.domain.repository.ServiceRepository;
import com.wheres.api.shared.exception.AccessForbiddenException;
import com.wheres.api.shared.exception.RecordNotFoundException;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@org.springframework.stereotype.Service
public class ReorderServicePhotosUseCase {

    private final ServiceRepository serviceRepository;
    private final AccountGateway accountGateway;
    private final ApplicationEventPublisher eventPublisher;

    public ReorderServicePhotosUseCase(ServiceRepository serviceRepository,
                                       AccountGateway accountGateway,
                                       ApplicationEventPublisher eventPublisher) {
        this.serviceRepository = serviceRepository;
        this.accountGateway = accountGateway;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public Service execute(String slug, List<Integer> order) {
        UUID accountId = accountGateway.getSessionAccount()
                .orElseThrow(() -> new IllegalStateException("User must be authenticated"))
                .getId();

        Service service = serviceRepository.findBySlug(slug)
                .orElseThrow(() -> new RecordNotFoundException(slug));

        if (!service.getOwnerAccountId().equals(accountId)) {
            throw new AccessForbiddenException();
        }

        List<String> current = service.getPhotoUrls();
        if (order.size() != current.size()) {
            throw new IllegalArgumentException("Order size does not match number of photos");
        }

        List<String> reordered = order.stream().map(current::get).toList();
        service.setPhotoUrls(reordered);
        Service saved = serviceRepository.save(service);
        eventPublisher.publishEvent(new ServiceSavedEvent(saved));
        return saved;
    }
}
