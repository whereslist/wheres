package com.wheres.api.personDocument.application.listener;

import com.wheres.api.person.domain.event.PersonSavedEvent;
import com.wheres.api.personDocument.application.usecase.IndexPersonUseCase;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class PersonEventListener {

    private final IndexPersonUseCase indexPersonUseCase;

    public PersonEventListener(IndexPersonUseCase indexPersonUseCase) {
        this.indexPersonUseCase = indexPersonUseCase;
    }

    @EventListener
    public void handlePersonSavedEvent(PersonSavedEvent event) {
        indexPersonUseCase.execute(event.person());
    }

}
