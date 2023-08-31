package com.whereslist.api.service;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import com.whereslist.api.exception.RecordNotFoundException;
import com.whereslist.api.model.Category;
import com.whereslist.api.model.City;
import com.whereslist.api.model.Place;
import com.whereslist.api.repository.CityRepository;
import com.whereslist.api.repository.PlaceRepository;

@Validated
@Service
public class PlaceService {
	private final PlaceRepository placeRepository;
	private final AddressService addressService;
	private final CategoryService categoryService;
	private final CityRepository cityRepository;

	public PlaceService(PlaceRepository placeRepository, CategoryService categoryService, AddressService addressService,
			CityRepository cityRepository) {
		this.placeRepository = placeRepository;
		this.categoryService = categoryService;
		this.addressService = addressService;
		this.cityRepository = cityRepository;
	}

	public Page<Place> listPageable(Pageable pageable) {
		return placeRepository.findAll(pageable);
	}

	public List<Place> list() {
		return placeRepository.findAll();
	}

	public Optional<Place> findById(Long placeId) {
		return placeRepository.findById(placeId);
	}

	@Transactional
	public Place create(Place place) {
		Long cityId = place.getAddress().getCity().getId();
		Long categoryId = place.getCategory().getId();

		City city = cityRepository.findById(cityId).orElseThrow(() -> new RecordNotFoundException(cityId));
		Category category = categoryService.findById(categoryId)
				.orElseThrow(() -> new RecordNotFoundException(categoryId));

		place.getAddress().setCity(city);
		place.setCategory(category);
		return placeRepository.save(place);
	}

	public Optional<Place> update(Long placeId, Place place) {
		return placeRepository.findById(placeId).map(existingPlace -> {
			Long addressId = place.getAddress().getId();
			Long cityId = place.getAddress().getCity().getId();
			Long categoryId = place.getCategory().getId();

			Category category = categoryService.findById(categoryId)
					.orElseThrow(() -> new RecordNotFoundException(categoryId));

			existingPlace.setName(place.getName());
			existingPlace.setAddress(addressService.update(addressId, place.getAddress(), cityId)
					.orElseThrow(() -> new RecordNotFoundException(cityId)));
			existingPlace.setPhoneNumber(place.getPhoneNumber());
			existingPlace.setCategory(category);
			existingPlace.setInformation(place.getInformation());
			existingPlace.setFilter(place.getFilter());		

			return placeRepository.save(existingPlace);
		});

	}

	public boolean delete(Long placeId) {
		if (placeRepository.existsById(placeId)) {
			placeRepository.deleteById(placeId);
			return true;
		}
		return false;
	}

}
