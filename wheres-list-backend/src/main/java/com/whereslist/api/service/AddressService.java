package com.whereslist.api.service;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import com.whereslist.api.model.Address;
import com.whereslist.api.model.City;
import com.whereslist.api.repository.AddressRepository;
import com.whereslist.api.repository.CityRepository;

import jakarta.persistence.EntityNotFoundException;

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

	public List<Address> list() {
		return addressRepository.findAll();
	}

	public Optional<Address> findById(Long id) {
		return addressRepository.findById(id);
	}

	public Address create(Address address) {
		return addressRepository.save(address);
	}

	public Optional<Address> update(Long id, Address updatedAddress, Long cityId) {
		return addressRepository.findById(id).map(existingAddress -> {
			City city = cityRepository.findById(cityId)
					.orElseThrow(() -> new EntityNotFoundException("City not found with ID: " + cityId));

			existingAddress.setCity(city);

			existingAddress.setAddressType(updatedAddress.getAddressType());
			existingAddress.setAddressName(updatedAddress.getAddressName());
			existingAddress.setNumber(updatedAddress.getNumber());
			existingAddress.setComplements(updatedAddress.getComplements());
			existingAddress.setPostalCode(updatedAddress.getPostalCode());

			return addressRepository.save(existingAddress);
		});
	}

	public boolean delete(Long id) {
		if (addressRepository.existsById(id)) {
			addressRepository.deleteById(id);
			return true;
		}
		return false;
	}
}
