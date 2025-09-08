package com.wheres.api.street.application.usecase;

import com.wheres.api.street.domain.entity.Street;
import com.wheres.api.street.domain.repository.StreetRepository;
import com.wheres.api.shared.exception.RecordNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class FindStreetByIdUseCase {
    private final StreetRepository streetRepository;

    public FindStreetByIdUseCase(StreetRepository streetRepository) {
        this.streetRepository = streetRepository;
    }

    public Street execute(Long id) {
        return streetRepository.findById(id).orElseThrow(() -> new RecordNotFoundException(id));
    }

}
