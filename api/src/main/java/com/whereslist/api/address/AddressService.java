package com.whereslist.api.address;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import com.whereslist.api.district.District;
import com.whereslist.api.district.DistrictRepository;
import com.whereslist.api.postalCode.PostalCode;
import com.whereslist.api.postalCode.PostalCodeService;
import com.whereslist.api.shared.exception.RecordNotFoundException;

@Validated
@Service
public class AddressService {
	private final AddressRepository addressRepository;
	private final DistrictRepository districtRepository;
	private final PostalCodeService postalCodeService;
	private final AddressRequestMapper addressRequestMapper;

	public AddressService(AddressRepository addressRepository, DistrictRepository districtRepository,
			PostalCodeService postalCodeService, AddressRequestMapper addressRequestMapper) {
		this.addressRepository = addressRepository;
		this.districtRepository = districtRepository;
		this.postalCodeService = postalCodeService;
		this.addressRequestMapper = addressRequestMapper;
	}

	public Page<Address> listPageable(@NonNull Pageable pageable) {
		return addressRepository.findAll(pageable);
	}

	public List<Address> listByDistrict(@NonNull Long districtId) {
		District district = districtRepository.findById(districtId)
				.orElseThrow(() -> new RecordNotFoundException(districtId));
		return addressRepository.findByDistrict(district);
	}

	public Optional<Address> findById(@NonNull Long addressId) {
		return addressRepository.findById(addressId);
	}

	public Address create(AddressRequestDTO addressRequestDTO) {
		Long districtId = addressRequestDTO.districtId();

		District district = districtRepository.findById(districtId)
				.orElseThrow(() -> new RecordNotFoundException(districtId));

		PostalCode postalCode = postalCodeService.findByIdOrCreate(addressRequestDTO.postalCodeRequestDTO());

		Address address = addressRequestMapper.toAddress(addressRequestDTO, district, postalCode);
		return addressRepository.save(address);
	}

	public Optional<Address> update(@NonNull Long addressId, Address address, @NonNull Long districtId) {

		return addressRepository.findById(addressId).map(existingAddress -> {
			District district = districtRepository.findById(districtId)
					.orElseThrow(() -> new RecordNotFoundException(districtId));

			existingAddress.setDistrict(district);

			return addressRepository.save(existingAddress);
		});
	}

	public void delete(@NonNull Long addressId) {
		Address address = addressRepository.findById(addressId)
				.orElseThrow(() -> new RecordNotFoundException(addressId));
		addressRepository.delete(address);
	}
}
