package com.whereslist.api.nationality.application.usecase;

import com.whereslist.api.nationality.application.dto.NationalityResponseDTO;
import com.whereslist.api.nationality.domain.entity.Nationality;
import com.whereslist.api.nationality.domain.repository.NationalityRepository;
import com.whereslist.api.nationality.infrastructure.mapper.NationalityMapper;
import com.whereslist.api.shared.exception.RecordNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
public class FindNationalityByIdUseCase {
    private final NationalityRepository nationalityRepository;

    public FindNationalityByIdUseCase(NationalityRepository nationalityRepository) {
        this.nationalityRepository = nationalityRepository;
    }

    public Nationality execute(Long id) {
        return nationalityRepository.findById(id)
                .orElseThrow(() -> new RecordNotFoundException(id));
    }

    public NationalityResponseDTO executeAsDto(Long id) {
        return NationalityMapper.toDTO(execute(id));
    }

}
