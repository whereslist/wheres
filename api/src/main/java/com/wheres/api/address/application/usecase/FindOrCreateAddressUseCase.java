package com.wheres.api.address.application.usecase;

import com.wheres.api.address.application.dto.AddressDTO;
import com.wheres.api.address.domain.entity.Address;
import com.wheres.api.address.domain.repository.AddressRepository;
import com.wheres.api.addressLine.application.usecase.FindOrCreateAddressLineUseCase;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
public class FindOrCreateAddressUseCase {
    private final AddressRepository addressRepository;
    private final FindOrCreateAddressLineUseCase findOrCreateAddressLineUseCase;

    public FindOrCreateAddressUseCase(AddressRepository addressRepository,
                                      FindOrCreateAddressLineUseCase findOrCreateAddressLineUseCase) {
        this.addressRepository = addressRepository;
        this.findOrCreateAddressLineUseCase = findOrCreateAddressLineUseCase;
    }

    @Transactional
    public Address execute(AddressDTO dto) {
        var addressLineDto = dto.addressLine();
        var addressLine = findOrCreateAddressLineUseCase.execute(addressLineDto);
        var address = Address.builder()
                .addressLine(addressLine)
                .number(dto.number())
                .unitNumber(dto.unitNumber())
                .build();
        return this.addressRepository.save(address);
    }
}