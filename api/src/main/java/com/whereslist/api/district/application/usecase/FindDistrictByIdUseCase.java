package com.whereslist.api.district.application.usecase;

import com.whereslist.api.district.domain.entity.District;
import com.whereslist.api.district.domain.repository.DistrictRepository;
import com.whereslist.api.shared.exception.RecordNotFoundException;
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
