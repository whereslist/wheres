package com.wheres.api.locality.application.usecase;

import com.wheres.api.locality.domain.entity.Locality;
import com.wheres.api.locality.domain.repository.LocalityRepository;
import com.wheres.api.shared.exception.RecordNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
public class FindLocalityByIdUseCase {
    private final LocalityRepository localityRepository;

    public FindLocalityByIdUseCase(LocalityRepository localityRepository) {
        this.localityRepository = localityRepository;
    }

    public Locality execute(Long id) {
        return localityRepository.findById(id)
                .orElseThrow(() -> new RecordNotFoundException(id));
    }
}
