package com.wheres.api.personDocument.application.usecase;

import com.wheres.api.person.domain.entity.Person;
import com.wheres.api.personDocument.domain.repository.PersonDocumentRepository;
import org.springframework.stereotype.Service;

@Service
public class IndexPersonUseCase {

    private final PersonDocumentRepository personDocumentRepository;

    public IndexPersonUseCase(PersonDocumentRepository personDocumentRepository) {
        this.personDocumentRepository = personDocumentRepository;
    }

    public void execute(Person person) {
        personDocumentRepository.save(person);
    }
}
