package com.whereslist.api.place;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import com.whereslist.api.account.Account;
import com.whereslist.api.account.AccountService;
import com.whereslist.api.address.AddressService;
import com.whereslist.api.category.Category;
import com.whereslist.api.category.CategoryService;
import com.whereslist.api.city.City;
import com.whereslist.api.city.CityRepository;
import com.whereslist.api.placeOwner.PlaceOwner;
import com.whereslist.api.placeOwner.PlaceOwnerService;
import com.whereslist.api.shared.exception.RecordNotFoundException;

@Validated
@Service
public class PlaceService {
	private final PlaceRepository placeRepository;
	private final CityRepository cityRepository;
	private final AddressService addressService;
	private final CategoryService categoryService;
	private final AccountService accountService;
	private final PlaceOwnerService placeOwnerService;
	private final PlaceRequestMapper placeRequestMapper;

	public PlaceService(PlaceRepository placeRepository, CityRepository cityRepository, AddressService addressService,
			CategoryService categoryService, AccountService accountService, PlaceOwnerService placeOwnerService,
			PlaceRequestMapper placeRequestMapper) {
		this.placeRepository = placeRepository;
		this.cityRepository = cityRepository;
		this.addressService = addressService;
		this.categoryService = categoryService;
		this.accountService = accountService;
		this.placeOwnerService = placeOwnerService;
		this.placeRequestMapper = placeRequestMapper;
	}

	public Page<Place> listPageable(@NonNull Pageable pageable) {
		return placeRepository.findAll(pageable);
	}

	public List<Place> list() {
		return placeRepository.findAll();
	}

	public Optional<Place> findById(@NonNull Long placeId) {
		return placeRepository.findById(placeId);
	}

	public Place create(PlaceRequestDTO placeRequestDTO) {
		Account account = accountService.getAccount().orElseThrow(() -> new RecordNotFoundException("Account"));

		Place place = placeRequestMapper.toPlace(placeRequestDTO);

		Long cityId = place.getAddress().getCity().getId();
		City city = cityRepository.findById(cityId).orElseThrow(() -> new RecordNotFoundException(cityId));
		place.getAddress().setCity(city);

		Long categoryId = place.getCategory().getId();
		Category category = categoryService.findById(categoryId)
				.orElseThrow(() -> new RecordNotFoundException(categoryId));
		place.setCategory(category);

		Optional<PlaceOwner> placeOwner = placeOwnerService.findPlaceOwnerByAccount(account);
		if (placeOwner.isPresent()) {
			placeOwnerService.addPlace(placeOwner.get(), place);
			place.setPlaceOwner(placeOwner.get());
		} else {
			PlaceOwner newPlaceOwner = new PlaceOwner();
			newPlaceOwner.setAccount(account);
			newPlaceOwner.setPlaces(List.of(place));
			place.setPlaceOwner(newPlaceOwner);
		}
		
		placeRepository.save(place);

		return place;
	}

	public Optional<Place> update(@NonNull Long placeId, Place place) {

		return placeRepository.findById(placeId).map(existingPlace -> {
			Long addressId = place.getAddress().getId();
			Long cityId = place.getAddress().getCity().getId();
			Long categoryId = place.getCategory().getId();

			Category category = categoryService.findById(categoryId)
					.orElseThrow(() -> new RecordNotFoundException(categoryId));
			existingPlace.setAlias(place.getAlias());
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

	public boolean delete(@NonNull Long placeId) {
		if (placeRepository.existsById(placeId)) {
			placeRepository.deleteById(placeId);
			return true;
		}
		return false;
	}
	/*
	 * public void verifyAccountAuthorizationForPlace(@NonNull Long
	 * accountId, @NonNull Long placeId) {
	 * 
	 * Place existingPlace = findById(placeId).orElseThrow(() -> new
	 * RecordNotFoundException(placeId));
	 * 
	 * if (!accountId.equals(existingPlace.getAccountId())) { throw new
	 * AccessForbiddenException(); } }
	 */
}
