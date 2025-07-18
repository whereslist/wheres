package com.wheres.api.district.application.usecase;

import com.wheres.api.district.domain.entity.District;
import com.wheres.api.district.domain.repository.DistrictRepository;
import com.wheres.api.shared.exception.RecordNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
public class FindDistrictByIdUseCase {
    private final DistrictRepository districtRepository;

    public FindDistrictByIdUseCase(DistrictRepository districtRepository) {
        this.districtRepository = districtRepository;
    }

    public District execute(Long id) {
        return districtRepository.findById(id)
                .orElseThrow(() -> new RecordNotFoundException(id));
    }
}
