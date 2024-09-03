package com.whereslist.api.place;

import com.whereslist.api.account.Account;
import com.whereslist.api.account.AccountService;
import com.whereslist.api.address.Address;
import com.whereslist.api.address.AddressService;
import com.whereslist.api.alias.Alias;
import com.whereslist.api.alias.AliasRequestDTO;
import com.whereslist.api.alias.AliasService;
import com.whereslist.api.category.Category;
import com.whereslist.api.category.CategoryService;
import com.whereslist.api.closedDays.ClosedDay;
import com.whereslist.api.closedDays.ClosedDayRequestMapper;
import com.whereslist.api.openingHour.OpeningHour;
import com.whereslist.api.openingHour.OpeningHourService;
import com.whereslist.api.placeOwner.PlaceOwner;
import com.whereslist.api.placeOwner.PlaceOwnerService;
import com.whereslist.api.alias.AliasType;
import com.whereslist.api.account.Role;
import com.whereslist.api.shared.exception.RecordNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Validated
@Service
public class PlaceService {

    private final PlaceRepository placeRepository;
    private final PlaceElasticsearchRepository placeElasticsearchRepository;
    private final AliasService aliasService;
    private final AddressService addressService;
    private final CategoryService categoryService;
    private final OpeningHourService openingHourService;
    private final AccountService accountService;
    private final PlaceOwnerService placeOwnerService;
    private final ClosedDayRequestMapper closedDayRequestMapper;
    private final PlaceRequestMapper placeRequestMapper;
    private final PlaceResponseMapper placeResponseMapper;

    public PlaceService(PlaceRepository placeRepository,
                        PlaceElasticsearchRepository placeElasticsearchRepository,
                        AliasService aliasService,
                        AddressService addressService,
                        CategoryService categoryService,
                        OpeningHourService openingHourService,
                        AccountService accountService,
                        PlaceOwnerService placeOwnerService,
                        ClosedDayRequestMapper closedDayRequestMapper,
                        PlaceRequestMapper placeRequestMapper,
                        PlaceResponseMapper placeResponseMapper) {
        this.placeRepository = placeRepository;
        this.placeElasticsearchRepository = placeElasticsearchRepository;
        this.aliasService = aliasService;
        this.addressService = addressService;
        this.categoryService = categoryService;
        this.openingHourService = openingHourService;
        this.accountService = accountService;
        this.placeOwnerService = placeOwnerService;
        this.closedDayRequestMapper = closedDayRequestMapper;
        this.placeRequestMapper = placeRequestMapper;
        this.placeResponseMapper = placeResponseMapper;
    }

    public List<Place> getPlacesByPlaceOwner() {
        Account account = accountService.getAccount().orElseThrow(() -> new RecordNotFoundException("Account"));
        PlaceOwner placeOwner = placeOwnerService.findPlaceOwnerByAccount(account)
                .orElseThrow(() -> new RecordNotFoundException("PlaceOwner"));
        return placeRepository.findByPlaceOwnerId(placeOwner.getId());
    }

    public Address getAddressByPlaceId(Long placeId) {
        return placeRepository.findAddressByPlaceId(placeId);
    }

    public Category getCategoryByPlaceId(Long placeId) {
        return placeRepository.findCategoryByPlaceId(placeId);
    }

    public List<OpeningHour> getOpeningHours(Long placeId) {
        return placeRepository.findOpeningHoursByPlaceId(placeId);
    }

    public List<ClosedDay> getClosedDays(Long placeId) {
        return placeRepository.findClosedDaysByPlaceId(placeId);
    }

    public PlaceResponseDTO findByAliasName(String aliasName) {
        return placeRepository.findByAliasName(aliasName).map(placeResponseMapper::toDTO)
                .orElseThrow(() -> new RecordNotFoundException(aliasName));
    }

    public Optional<Place> findById(@NonNull Long placeId) {
        return placeRepository.findById(placeId);
    }

    @Transactional
    public Place create(PlaceRequestDTO placeRequestDTO) {
        Account account = accountService.getAccount().orElseThrow(() -> new RecordNotFoundException("Account"));

        Alias alias = aliasService
                .create(new AliasRequestDTO(placeRequestDTO.placeAlias(), AliasType.PLACE.getValue()));

        Address address = addressService.create(placeRequestDTO.address());
        Category category = categoryService.findById(placeRequestDTO.categoryId());

        List<OpeningHour> openingHours = placeRequestDTO.openingHours() != null
                ? placeRequestDTO.openingHours().stream()
                .map(openingHourService::create).toList()
                : new ArrayList<>();

        List<ClosedDay> closedDays = placeRequestDTO.closedDays() != null
                ? placeRequestDTO.closedDays().stream()
                .map(closedDayRequestMapper::toClosedDay).toList()
                : new ArrayList<>();

        Place place = placeRequestMapper.toPlace(placeRequestDTO, alias, address, category, openingHours, closedDays);

        Optional<PlaceOwner> placeOwner = placeOwnerService.findPlaceOwnerByAccount(account);

        if (placeOwner.isPresent()) {
            place.setPlaceOwner(placeOwner.get());
        } else {
            PlaceOwner newPlaceOwner = new PlaceOwner();
            account.getRoles().add(Role.ROLE_PLACE_OWNER);
            accountService.save(account);
            newPlaceOwner.setAccount(account);

            place.setPlaceOwner(newPlaceOwner);
        }

        Place newPlace = placeRepository.save(place);
        placeElasticsearchRepository.save(this.placeRequestMapper.toPlaceDocument(newPlace));
        return newPlace;
    }

    /*
     * public Optional<Place> update(@NonNull Long placeId, Place place) {
     *
     * return placeRepository.findById(placeId).map(existingPlace -> { Long
     * addressId = place.getAddress().getId(); Long districtId =
     * place.getAddress().getDistrict().getId(); Long categoryId =
     * place.getCategory().getId();
     *
     * Category category = categoryService.findById(categoryId);
     *
     * existingPlace.setAlias(place.getAlias());
     * existingPlace.setName(place.getName());
     * existingPlace.setAddress(addressService.update(addressId, place.getAddress(),
     * districtId) .orElseThrow(() -> new RecordNotFoundException(districtId)));
     * existingPlace.setPhoneNumber(place.getPhoneNumber());
     * existingPlace.setCategory(category);
     * existingPlace.setInformation(place.getInformation());
     * existingPlace.setFilter(place.getFilter());
     *
     * return placeRepository.save(existingPlace); });
     *
     * }
     */
    public boolean delete(@NonNull Long placeId) {
        if (placeRepository.existsById(placeId)) {
            placeRepository.deleteById(placeId);
            placeElasticsearchRepository.deleteById(placeId);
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
