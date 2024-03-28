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
import com.whereslist.api.shared.exception.AccessForbiddenException;
import com.whereslist.api.shared.exception.RecordNotFoundException;

@Validated
@Service
public class PlaceService {
	private final PlaceRepository placeRepository;
	private final CityRepository cityRepository;
	private final AddressService addressService;
	private final CategoryService categoryService;
	private final AccountService accountService;

	public PlaceService(PlaceRepository placeRepository, CityRepository cityRepository, AddressService addressService,
			CategoryService categoryService, AccountService accountService) {
		this.placeRepository = placeRepository;
		this.cityRepository = cityRepository;
		this.addressService = addressService;
		this.categoryService = categoryService;
		this.accountService = accountService;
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

	public Place create(Place place) {

		Account authenticatedAccount = accountService.getAccount()
				.orElseThrow(() -> new RecordNotFoundException("Account"));

		place.setAccountId(authenticatedAccount.getId());
/*
		boolean isAdmin = authenticatedAccount.getRole().equals(Role.ROLE_ADMIN);

		if (place.getFilter().isRequested() && !isAdmin) {
			throw new AccessForbiddenException();
		}
*/
		Long cityId = place.getAddress().getCity().getId();
		Long categoryId = place.getCategory().getId();

		City city = cityRepository.findById(cityId).orElseThrow(() -> new RecordNotFoundException(cityId));
		Category category = categoryService.findById(categoryId)
				.orElseThrow(() -> new RecordNotFoundException(categoryId));

		place.getAddress().setCity(city);
		place.setCategory(category);

		return placeRepository.save(place);

	}

	public Optional<Place> update(@NonNull Long placeId, Place place) {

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

	public boolean delete(@NonNull Long placeId) {
		if (placeRepository.existsById(placeId)) {
			placeRepository.deleteById(placeId);
			return true;
		}
		return false;
	}

	public void verifyAccountAuthorizationForPlace(Account authenticatedAccount, @NonNull Long placeId) {

		Place existingPlace = findById(placeId).orElseThrow(() -> new RecordNotFoundException(placeId));

		if (!authenticatedAccount.getId().equals(existingPlace.getAccountId())) {
			throw new AccessForbiddenException();
		}
	}

}
