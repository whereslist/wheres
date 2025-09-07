package com.wheres.api.region.application.usecase;

import com.wheres.api.region.domain.entity.Region;
import com.wheres.api.shared.exception.RecordNotFoundException;
import com.wheres.api.region.domain.repository.RegionRepository;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
public class FindRegionByIdUseCase {
    private final RegionRepository regionRepository;

    public FindRegionByIdUseCase(RegionRepository regionRepository) {
        this.regionRepository = regionRepository;
    }

    public Region execute(Long id) {
        return regionRepository.findById(id).orElseThrow(() -> new RecordNotFoundException(id));
    }

}
