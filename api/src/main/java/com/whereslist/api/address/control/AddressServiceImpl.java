package com.whereslist.api.address.control;

import com.whereslist.api.address.boundary.AddressRequestDTO;
import com.whereslist.api.address.boundary.AddressService;
import com.whereslist.api.address.entity.Address;
import com.whereslist.api.addressLine.entity.AddressLine;
import com.whereslist.api.addressLine.boundary.AddressLineService;
import com.whereslist.api.shared.exception.RecordNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.Optional;

@Service
@Validated
public class AddressServiceImpl implements AddressService {

    private final AddressRepository addressRepository;
    private final AddressLineService addressLineService;
    private final AddressRequestMapper addressRequestMapper;

    public AddressServiceImpl(AddressRepository addressRepository, AddressLineService addressLineService,
                              AddressRequestMapper addressRequestMapper) {
        this.addressRepository = addressRepository;
        this.addressLineService = addressLineService;
        this.addressRequestMapper = addressRequestMapper;
    }

    @Override
    public Page<Address> listPageable(@NonNull Pageable pageable) {
        return addressRepository.findAll(pageable);
    }

    @Override
    public Optional<Address> findById(@NonNull Long addressId) {
        return addressRepository.findById(addressId);
    }

    @Override
    public Address create(AddressRequestDTO addressRequestDTO) {
        AddressLine addressLine = addressLineService.findOrCreate(addressRequestDTO.addressLineRequestDTO());

        return addressRequestMapper.toAddress(addressRequestDTO, addressLine);
    }

    /*
        public Optional<Address> update(@NonNull Long addressId, Address address, @NonNull Long districtId) {

            return addressRepository.findById(addressId).map(existingAddress -> {
                District district = districtRepository.findById(districtId)
                        .orElseThrow(() -> new RecordNotFoundException(districtId));

                // existingAddress.setDistrict(district);

                return addressRepository.save(existingAddress);
            });
        }
    */

    @Override
    public void delete(@NonNull Long addressId) {
        Address address = addressRepository.findById(addressId)
                .orElseThrow(() -> new RecordNotFoundException(addressId));
        addressRepository.delete(address);
    }
}
