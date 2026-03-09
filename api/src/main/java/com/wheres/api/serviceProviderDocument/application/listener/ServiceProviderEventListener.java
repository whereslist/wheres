package com.wheres.api.serviceProviderDocument.application.listener;

import com.wheres.api.serviceProviderDocument.application.usecase.IndexServiceProviderUseCase;
import com.wheres.api.serviceProvider.domain.event.ServiceProviderSavedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class ServiceProviderEventListener {

    private static final Logger logger = LoggerFactory.getLogger(ServiceProviderEventListener.class);

    private final IndexServiceProviderUseCase indexUseCase;

    public ServiceProviderEventListener(IndexServiceProviderUseCase indexUseCase) {
        this.indexUseCase = indexUseCase;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleServiceProviderSavedEvent(ServiceProviderSavedEvent event) {
        try {
            indexUseCase.execute(event.getServiceProvider());
        } catch (Exception e) {
            logger.error("Failed to index professional profile {} to Elasticsearch: {}",
                    event.getServiceProvider().getId(), e.getMessage());
        }
    }
}
