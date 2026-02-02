package com.wheres.api.placeDocument.application.listener;

import com.wheres.api.place.domain.event.PlaceSavedEvent;
import com.wheres.api.placeDocument.application.usecase.IndexPlaceUseCase;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class PlaceEventListener {

    private final IndexPlaceUseCase indexPlaceUseCase;

    public PlaceEventListener(IndexPlaceUseCase indexPlaceUseCase) {
        this.indexPlaceUseCase = indexPlaceUseCase;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handlePlaceSavedEvent(PlaceSavedEvent event) {
        indexPlaceUseCase.execute(event.place());
    }
}
