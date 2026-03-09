package com.wheres.api.serviceProvider.application.usecase;

import com.wheres.api.account.domain.gateway.AccountGateway;
import com.wheres.api.serviceProvider.domain.entity.ServiceProvider;
import com.wheres.api.serviceProvider.domain.event.ServiceProviderSavedEvent;
import com.wheres.api.serviceProvider.domain.repository.ServiceProviderRepository;
import com.wheres.api.shared.exception.AccessForbiddenException;
import com.wheres.api.shared.exception.RecordNotFoundException;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ReorderServiceProviderGalleryUseCase {

    private final ServiceProviderRepository serviceProviderRepository;
    private final AccountGateway accountGateway;
    private final ApplicationEventPublisher eventPublisher;

    public ReorderServiceProviderGalleryUseCase(
            ServiceProviderRepository serviceProviderRepository,
            AccountGateway accountGateway,
            ApplicationEventPublisher eventPublisher) {
        this.serviceProviderRepository = serviceProviderRepository;
        this.accountGateway = accountGateway;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public ServiceProvider execute(String aliasName, List<Integer> order) {
        UUID accountId = accountGateway.getSessionAccount()
                .orElseThrow(() -> new IllegalStateException("User must be authenticated"))
                .getId();

        ServiceProvider profile = serviceProviderRepository.findByAliasName(aliasName)
                .orElseThrow(() -> new RecordNotFoundException("service provider " + aliasName));

        if (!profile.getOwnerAccountId().equals(accountId)) {
            throw new AccessForbiddenException();
        }

        List<String> current = profile.getGalleryUrls();
        if (order.size() != current.size()) {
            throw new IllegalArgumentException("Order size does not match gallery size");
        }

        List<String> reordered = order.stream().map(current::get).toList();
        profile.setGalleryUrls(reordered);

        ServiceProvider saved = serviceProviderRepository.save(profile);
        eventPublisher.publishEvent(new ServiceProviderSavedEvent(saved));
        return saved;
    }
}
