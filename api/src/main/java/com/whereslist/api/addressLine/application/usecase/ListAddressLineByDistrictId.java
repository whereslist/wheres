package com.whereslist.api.addressLine.application.usecase;

import com.whereslist.api.addressLine.domain.entity.AddressLine;
import com.whereslist.api.addressLine.domain.repository.AddressLineRepository;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;

@Service
@Validated
public class ListAddressLineByDistrictId {
    private final AddressLineRepository addressLineRepository;

    public ListAddressLineByDistrictId(AddressLineRepository addressLineRepository) {
        this.addressLineRepository = addressLineRepository;
    }

    public List<AddressLine> execute(Long districtId) {
        return addressLineRepository.listByDistrictId(districtId);
    }
}
