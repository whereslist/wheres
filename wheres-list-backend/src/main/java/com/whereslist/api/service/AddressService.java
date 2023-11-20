package com.whereslist.api.service;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import com.whereslist.api.exception.RecordNotFoundException;
import com.whereslist.api.model.Address;
import com.whereslist.api.model.City;
import com.whereslist.api.repository.AddressRepository;
import com.whereslist.api.repository.CityRepository;

@Validated
@Service
public class AddressService {
	private final AddressRepository addressRepository;
	private final CityRepository cityRepository;

	public AddressService(AddressRepository addressRepository, CityRepository cityRepository) {
		this.addressRepository = addressRepository;
		this.cityRepository = cityRepository;
	}

	public Page<Address> listPageable(Pageable pageable) {
		return addressRepository.findAll(pageable);
	}

	public List<Address> listForCity(Long cityId) {
		City city = cityRepository.findById(cityId).orElseThrow(() -> new RecordNotFoundException(cityId));
		return addressRepository.findByCity(city);
	}

	public Optional<Address> findById(Long addressId) {
		return addressRepository.findById(addressId);
	}

	public Address create(Address address) {
		Long cityId = address.getCity().getId();
		City city = cityRepository.findById(cityId).orElseThrow(() -> new RecordNotFoundException(cityId));
		address.setCity(city);
		return addressRepository.save(address);
	}

	public Optional<Address> update(Long addressId, Address address, Long cityId) {

		return addressRepository.findById(addressId).map(existingAddress -> {
			City city = cityRepository.findById(cityId).orElseThrow(() -> new RecordNotFoundException(cityId));

			existingAddress.setCity(city);
			existingAddress.setAddressType(address.getAddressType());
			existingAddress.setAddressName(address.getAddressName());
			existingAddress.setNumber(address.getNumber());
			existingAddress.setAdditionalComplements(address.getAdditionalComplements());
			existingAddress.setPostalCode(address.getPostalCode());

			return addressRepository.save(existingAddress);
		});
	}

	public void delete(Long addressId) {
		Address address = addressRepository.findById(addressId)
				.orElseThrow(() -> new RecordNotFoundException(addressId));
		addressRepository.delete(address);
	}
}
