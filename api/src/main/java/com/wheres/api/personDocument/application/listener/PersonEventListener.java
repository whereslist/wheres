package com.wheres.api.personDocument.application.listener;

import com.wheres.api.person.domain.event.PersonSavedEvent;
import com.wheres.api.person.domain.repository.PersonRepository;
import com.wheres.api.personDocument.application.usecase.IndexPersonUseCase;
import com.wheres.api.shared.exception.RecordNotFoundException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class PersonEventListener {

    private final IndexPersonUseCase indexPersonUseCase;
    private final PersonRepository personRepository;

    public PersonEventListener(IndexPersonUseCase indexPersonUseCase, PersonRepository personRepository) {
        this.indexPersonUseCase = indexPersonUseCase;
        this.personRepository = personRepository;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = true)
    @TransactionalEventListener
    public void handlePersonSavedEvent(PersonSavedEvent event) {
        var person = personRepository.findById(event.personId())
                .orElseThrow(() -> new RecordNotFoundException(event.personId()));

        indexPersonUseCase.execute(person);
    }

}
