package com.wheres.api.street.application.usecase;

import com.wheres.api.street.domain.entity.Street;
import com.wheres.api.street.domain.repository.StreetRepository;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;

@Service
@Validated
public class ListStreetByDistrictId {
    private final StreetRepository streetRepository;

    public ListStreetByDistrictId(StreetRepository streetRepository) {
        this.streetRepository = streetRepository;
    }

    public List<Street> execute(Long districtId) {
        return streetRepository.listByDistrictId(districtId);
    }
}
