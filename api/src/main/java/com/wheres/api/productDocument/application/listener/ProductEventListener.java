package com.wheres.api.productDocument.application.listener;

import com.wheres.api.product.domain.event.ProductSavedEvent;
import com.wheres.api.productDocument.application.usecase.IndexProductUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class ProductEventListener {

    private static final Logger logger = LoggerFactory.getLogger(ProductEventListener.class);

    private final IndexProductUseCase indexProductUseCase;

    public ProductEventListener(IndexProductUseCase indexProductUseCase) {
        this.indexProductUseCase = indexProductUseCase;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleProductSavedEvent(ProductSavedEvent event) {
        try {
            indexProductUseCase.execute(event.product());
        } catch (Exception e) {
            logger.error("Failed to index product {} to Elasticsearch: {}", event.product().getId(), e.getMessage());
        }
    }
}
