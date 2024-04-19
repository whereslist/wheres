package com.whereslist.api.address;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import com.whereslist.api.addressLine.AddressLine;
import com.whereslist.api.addressLine.AddressLineService;
import com.whereslist.api.shared.exception.RecordNotFoundException;

@Validated
@Service
public class AddressService {
	private final AddressRepository addressRepository;
	private final AddressLineService addressLineService;
	private final AddressRequestMapper addressRequestMapper;

	public AddressService(AddressRepository addressRepository, AddressLineService addressLineService,
			AddressRequestMapper addressRequestMapper) {
		this.addressRepository = addressRepository;
		this.addressLineService = addressLineService;
		this.addressRequestMapper = addressRequestMapper;
	}

	public Page<Address> listPageable(@NonNull Pageable pageable) {
		return addressRepository.findAll(pageable);
	}

	public Optional<Address> findById(@NonNull Long addressId) {
		return addressRepository.findById(addressId);
	}

	public Address create(AddressRequestDTO addressRequestDTO) {
		AddressLine addressLine = addressLineService.findOrCreate(addressRequestDTO.addressLineRequestDTO());

		Address address = addressRequestMapper.toAddress(addressRequestDTO, addressLine);
		return addressRepository.save(address);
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
	public void delete(@NonNull Long addressId) {
		Address address = addressRepository.findById(addressId)
				.orElseThrow(() -> new RecordNotFoundException(addressId));
		addressRepository.delete(address);
	}
}
