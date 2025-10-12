package com.wheres.api.nationality.application.usecase;

import com.wheres.api.nationality.domain.entity.Nationality;
import com.wheres.api.nationality.domain.repository.NationalityRepository;
import com.wheres.api.shared.exception.RecordNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.UUID;

@Service
@Validated
public class FindNationalityByIdUseCase {
    private final NationalityRepository nationalityRepository;

    public FindNationalityByIdUseCase(NationalityRepository nationalityRepository) {
        this.nationalityRepository = nationalityRepository;
    }

    public Nationality execute(UUID id) {
        return nationalityRepository.findById(id)
                .orElseThrow(() -> new RecordNotFoundException(id));
    }

}
