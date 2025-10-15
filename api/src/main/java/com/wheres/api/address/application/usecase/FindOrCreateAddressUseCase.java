package com.wheres.api.address.application.usecase;

import com.wheres.api.address.application.dto.AddressDTO;
import com.wheres.api.address.domain.entity.Address;
import com.wheres.api.address.domain.repository.AddressRepository;
import com.wheres.api.street.application.usecase.FindOrCreateStreetUseCase;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
public class FindOrCreateAddressUseCase {
    private final AddressRepository addressRepository;
    private final FindOrCreateStreetUseCase findOrCreateStreetUseCase;

    public FindOrCreateAddressUseCase(AddressRepository addressRepository,
                                      FindOrCreateStreetUseCase findOrCreateStreetUseCase) {
        this.addressRepository = addressRepository;
        this.findOrCreateStreetUseCase = findOrCreateStreetUseCase;
    }

    @Transactional
    public Address execute(AddressDTO dto) {
        var streetDto = dto.street();
        var street = findOrCreateStreetUseCase.execute(streetDto);
        var address = Address.builder()
                .street(street)
                .number(dto.number())
                .unitNumber(dto.unitNumber())
                .build();
        return this.addressRepository.save(address);
    }
}