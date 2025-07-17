package com.whereslist.api.addressLine.application.usecase;

import com.whereslist.api.addressLine.domain.entity.AddressLine;
import com.whereslist.api.addressLine.domain.repository.AddressLineRepository;
import com.whereslist.api.shared.exception.RecordNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class FindAddressLineByIdUseCase {
    private final AddressLineRepository addressLineRepository;

    public FindAddressLineByIdUseCase(AddressLineRepository addressLineRepository) {
        this.addressLineRepository = addressLineRepository;
    }

    public AddressLine execute(Long id) {
        return addressLineRepository.findById(id).orElseThrow(() -> new RecordNotFoundException(id));
    }

}
