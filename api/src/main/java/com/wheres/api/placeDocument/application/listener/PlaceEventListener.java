package com.wheres.api.placeDocument.application.listener;

import com.wheres.api.place.domain.event.PlaceSavedEvent;
import com.wheres.api.placeDocument.application.usecase.IndexPlaceUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class PlaceEventListener {

    private static final Logger logger = LoggerFactory.getLogger(PlaceEventListener.class);

    private final IndexPlaceUseCase indexPlaceUseCase;

    public PlaceEventListener(IndexPlaceUseCase indexPlaceUseCase) {
        this.indexPlaceUseCase = indexPlaceUseCase;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handlePlaceSavedEvent(PlaceSavedEvent event) {
        try {
            indexPlaceUseCase.execute(event.place());
        } catch (Exception e) {
            logger.error("Failed to index place {} to Elasticsearch: {}", event.place().getId(), e.getMessage());
        }
    }
}
