package com.wheres.api.serviceDocument.application.listener;

import com.wheres.api.service.domain.event.ServiceSavedEvent;
import com.wheres.api.serviceDocument.application.usecase.IndexServiceUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class ServiceEventListener {

    private static final Logger logger = LoggerFactory.getLogger(ServiceEventListener.class);

    private final IndexServiceUseCase indexServiceUseCase;

    public ServiceEventListener(IndexServiceUseCase indexServiceUseCase) {
        this.indexServiceUseCase = indexServiceUseCase;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleServiceSavedEvent(ServiceSavedEvent event) {
        try {
            indexServiceUseCase.execute(event.service());
        } catch (Exception e) {
            logger.error("Failed to index service {} to Elasticsearch: {}", event.service().getId(), e.getMessage());
        }
    }
}
