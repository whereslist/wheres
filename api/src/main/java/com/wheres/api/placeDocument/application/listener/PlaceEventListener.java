package com.wheres.api.placeDocument.application.listener;

import com.wheres.api.place.domain.event.PlaceSavedEvent;
import com.wheres.api.placeDocument.application.usecase.IndexPlaceUseCase;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class PlaceEventListener {

    private final IndexPlaceUseCase indexPlaceUseCase;

    public PlaceEventListener(IndexPlaceUseCase indexPlaceUseCase) {
        this.indexPlaceUseCase = indexPlaceUseCase;
    }

    @EventListener
    public void handlePlaceSavedEvent(PlaceSavedEvent event) {
        indexPlaceUseCase.execute(event.place());
    }
}
