package com.whereslist.api.address.application.usecase;

import com.whereslist.api.address.domain.entity.Address;
import com.whereslist.api.address.domain.repository.AddressRepository;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.Optional;

@Service
@Validated
public class FindAddressByIdUseCase {
    private final AddressRepository addressRepository;

    public FindAddressByIdUseCase(AddressRepository addressRepository) {
        this.addressRepository = addressRepository;
    }

    public Optional<Address> execute(Long id) {
        return addressRepository.findById(id);
    }

}