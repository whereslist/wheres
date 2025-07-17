package com.whereslist.api.address.application.usecase;

import com.whereslist.api.address.application.dto.AddressRequestDTO;
import com.whereslist.api.address.domain.entity.Address;
import com.whereslist.api.address.domain.repository.AddressRepository;
import com.whereslist.api.addressLine.application.usecase.FindAddressLineOrSaveUseCase;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
public class CreateAddressUseCase {
    private final AddressRepository addressRepository;
    private final FindAddressLineOrSaveUseCase findAddressLineOrSaveUseCase;

    public CreateAddressUseCase(AddressRepository addressRepository,
                                FindAddressLineOrSaveUseCase findAddressLineOrSaveUseCase) {
        this.addressRepository = addressRepository;
        this.findAddressLineOrSaveUseCase = findAddressLineOrSaveUseCase;
    }

    public Address execute(AddressRequestDTO dto) {
        var addressLineDto = dto.addressLineRequestDTO();
        var addressLine = findAddressLineOrSaveUseCase.execute(addressLineDto);
        var address = Address.builder()
                .addressLine(addressLine)
                .number(dto.number())
                .unitNumber(dto.unitNumber())
                .build();
        return this.addressRepository.save(address);
    }
}