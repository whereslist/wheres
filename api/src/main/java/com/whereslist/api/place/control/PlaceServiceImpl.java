package com.whereslist.api.place.control;

import com.whereslist.api.account.boundary.AccountService;
import com.whereslist.api.account.entity.Account;
import com.whereslist.api.account.entity.Role;
import com.whereslist.api.address.boundary.AddressService;
import com.whereslist.api.address.entity.Address;
import com.whereslist.api.alias.boundary.AliasRequestDTO;
import com.whereslist.api.alias.boundary.AliasService;
import com.whereslist.api.alias.entity.AliasType;
import com.whereslist.api.category.boundary.CategoryService;
import com.whereslist.api.category.entity.Category;
import com.whereslist.api.closedDays.control.ClosedDayRequestMapper;
import com.whereslist.api.closedDays.entity.ClosedDay;
import com.whereslist.api.elasticsearch.place.PlaceElasticsearchRepository;
import com.whereslist.api.openingHour.boundary.OpeningHourService;
import com.whereslist.api.openingHour.control.OpeningHourResponseMapper;
import com.whereslist.api.openingHour.entity.OpeningHour;
import com.whereslist.api.place.boundary.FilterRequestDTO;
import com.whereslist.api.place.boundary.PlaceCreateRequestDTO;
import com.whereslist.api.place.boundary.PlaceResponseDTO;
import com.whereslist.api.place.boundary.PlaceService;
import com.whereslist.api.place.entity.Place;
import com.whereslist.api.placeOwner.boundary.PlaceOwnerService;
import com.whereslist.api.placeOwner.entity.PlaceOwner;
import com.whereslist.api.shared.exception.AccountNotFoundException;
import com.whereslist.api.shared.exception.ElementAlreadyPresentException;
import com.whereslist.api.shared.exception.RecordNotFoundException;
import com.whereslist.api.upload.boundary.StorageService;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Validated
@Service
public class PlaceServiceImpl implements PlaceService {

    private final PlaceRepository placeRepository;
    private final PlaceElasticsearchRepository placeElasticsearchRepository;
    private final AliasService aliasService;
    private final AddressService addressService;
    private final CategoryService categoryService;
    private final OpeningHourService openingHourService;
    private final AccountService accountService;
    private final PlaceOwnerService placeOwnerService;
    private final StorageService storageService;
    private final ClosedDayRequestMapper closedDayRequestMapper;
    private final PlaceRequestMapper placeRequestMapper;
    private final PlaceResponseMapper placeResponseMapper;
    private final OpeningHourResponseMapper openingHourResponseMapper;

    public PlaceServiceImpl(PlaceRepository placeRepository,
                            PlaceElasticsearchRepository placeElasticsearchRepository,
                            AliasService aliasService,
                            AddressService addressService,
                            CategoryService categoryService,
                            OpeningHourService openingHourService,
                            AccountService accountService,
                            PlaceOwnerService placeOwnerService,
                            StorageService storageService,
                            ClosedDayRequestMapper closedDayRequestMapper,
                            PlaceRequestMapper placeRequestMapper,
                            PlaceResponseMapper placeResponseMapper,
                            OpeningHourResponseMapper openingHourResponseMapper) {
        this.placeRepository = placeRepository;
        this.placeElasticsearchRepository = placeElasticsearchRepository;
        this.aliasService = aliasService;
        this.addressService = addressService;
        this.categoryService = categoryService;
        this.openingHourService = openingHourService;
        this.accountService = accountService;
        this.placeOwnerService = placeOwnerService;
        this.storageService = storageService;
        this.closedDayRequestMapper = closedDayRequestMapper;
        this.placeRequestMapper = placeRequestMapper;
        this.placeResponseMapper = placeResponseMapper;
        this.openingHourResponseMapper = openingHourResponseMapper;
    }

    @Override
    public PlaceResponseDTO findByAliasName(String aliasName) {

        var place = getPlaceByAliasName(aliasName);
        var openingHoursByDayResponseDTO = openingHourResponseMapper.
                toDTO(place.getInformation().getWeeklyClosedDays(), place.getInformation().getWeeklyOpeningHours());

        return placeResponseMapper.toDTO(place, openingHoursByDayResponseDTO);
    }

    @Override
    public boolean isAliasNameExists(String aliasName) {
        return placeRepository.findByAliasName(aliasName).isPresent();
    }

    @Override
    public boolean isOpen(String aliasName) {
        var place = getPlaceByAliasName(aliasName);
        return Optional.ofNullable(place)
                .map(Place::isOpen)
                .orElse(false);
    }

    @Override
    public List<PlaceResponseDTO> getPlacesByPlaceOwner() {
        var account = getCurrentAccount();
        var places = placeRepository.findAllByPlaceOwner_Account_Id(account.getId());
        var placeResponseDTOs = new ArrayList<PlaceResponseDTO>();
        for (var place : places) {
            var openingHoursByDayResponseDTO = openingHourResponseMapper
                    .toDTO(place.getInformation().getWeeklyClosedDays(), place.getInformation().getWeeklyOpeningHours());
            placeResponseDTOs.add(placeResponseMapper.toDTO(place, openingHoursByDayResponseDTO));
        }
        return placeResponseDTOs;
    }

    @Override
    public List<OpeningHour> getOpeningHoursByPlace(String aliasName) {
        var place = getPlaceByAliasName(aliasName);
        return place.getInformation().getWeeklyOpeningHours().getOpeningHours();
    }

    @Override
    public List<ClosedDay> getClosedDaysByPlace(String aliasName) {
        var place = getPlaceByAliasName(aliasName);
        return place.getInformation().getWeeklyClosedDays().getClosedDays();
    }

    @Override
    public Address getAddressByPlace(String aliasName) {
        var place = getPlaceByAliasName(aliasName);
        return place.getAddress();
    }

    @Override
    public Category getCategoryByPlace(String aliasName) {
        var place = getPlaceByAliasName(aliasName);
        return place.getCategory();
    }

    @Override
    public String getPhotoUrlByPlace(String aliasName) {
        var place = getPlaceByAliasName(aliasName);
        var photoUrl = place.getPhotoUrl();
        return storageService.load(photoUrl);
    }

    @Override
    @Transactional
    public void create(PlaceCreateRequestDTO placeCreateRequestDTO) {

        var account = getCurrentAccount();

        var alias = aliasService
                .create(new AliasRequestDTO(placeCreateRequestDTO.placeAlias(), AliasType.PLACE.getValue()));

        var address = addressService.create(placeCreateRequestDTO.address());

        var category = categoryService.findById(placeCreateRequestDTO.categoryId());

        var openingHours = placeCreateRequestDTO.openingHours() != null
                ? placeCreateRequestDTO.openingHours().stream()
                .map(openingHourService::create).toList()
                : new ArrayList<OpeningHour>(1);

        var closedDays = placeCreateRequestDTO.closedDays() != null
                ? placeCreateRequestDTO.closedDays().stream()
                .map(closedDayRequestMapper::toClosedDay).toList()
                : new ArrayList<ClosedDay>(1);

        var place = placeRequestMapper.toPlace(placeCreateRequestDTO, alias, address, category, openingHours, closedDays);

        placeOwnerService.findPlaceOwnerByAccount(account)
                .ifPresentOrElse(
                        place::setPlaceOwner, () -> {
                            accountService.updateRole(account, Role.ROLE_PLACE_OWNER);
                            var newPlaceOwner = new PlaceOwner();
                            accountService.refreshUserDetail(account.getUsername());
                            newPlaceOwner.setAccount(account);
                            place.setPlaceOwner(newPlaceOwner);
                        }
                );

        var newPlace = placeRepository.save(place);
        placeElasticsearchRepository.save(this.placeRequestMapper.toPlaceDocument(newPlace));
    }

    @Override
    @Transactional
    public void updateName(String aliasName, String name) {
        var place = getPlaceByAliasName(aliasName);
        place.setName(name);
        var placeUpdated = placeRepository.save(place);
        placeElasticsearchRepository.save(this.placeRequestMapper.toPlaceDocument(placeUpdated));
    }

    @Override
    public void updateDescription(String aliasName, String description) {
        var place = getPlaceByAliasName(aliasName);
        place.setDescription(description);
        var placeUpdated = placeRepository.save(place);
        placeElasticsearchRepository.save(this.placeRequestMapper.toPlaceDocument(placeUpdated));
    }

    @Override
    @Transactional
    public void updateAlias(String aliasName, String aliasNameUpdated) {

        if (isAliasNameExists(aliasNameUpdated)) {
            throw new ElementAlreadyPresentException(aliasNameUpdated);
        }

        var place = getPlaceByAliasName(aliasName);

        place.getAlias().setAliasName(aliasNameUpdated);
        var placeUpdated = placeRepository.save(place);
        placeElasticsearchRepository.save(this.placeRequestMapper.toPlaceDocument(placeUpdated));
    }

    @Override
    @Transactional
    public void updateFilter(String aliasName, FilterRequestDTO filterRequestDTO) {
        var place = getPlaceByAliasName(aliasName);

        place.getFilter().setCommercial(filterRequestDTO.isCommercial());
        place.getFilter().setMobile(filterRequestDTO.isMobile());
        place.getFilter().setNature(filterRequestDTO.isNature());
        place.getFilter().setResidence(filterRequestDTO.isResidence());
        place.getFilter().setPublicSpace(filterRequestDTO.isPublicSpace());

        var placeUpdated = placeRepository.save(place);
        placeElasticsearchRepository.save(this.placeRequestMapper.toPlaceDocument(placeUpdated));
    }

    @Override
    @Transactional
    public void updateCategory(String aliasName, Long categoryId) {
        var place = getPlaceByAliasName(aliasName);
        var category = categoryService.findById(categoryId);
        place.setCategory(category);
        var placeUpdated = placeRepository.save(place);
        placeElasticsearchRepository.save(this.placeRequestMapper.toPlaceDocument(placeUpdated));
    }

    @Override
    @Transactional
    public String uploadPhoto(String aliasName, MultipartFile file) {

        if (storageService.isInvalidFile(file)) {
            return removePhoto(aliasName);
        }

        var fileName = storageService.uploadFile(file);
        var place = getPlaceByAliasName(aliasName);

        place.setPhotoUrl(fileName);
        placeRepository.save(place);

        return storageService.load(fileName);
    }

    @Override
    @Transactional
    public String removePhoto(String aliasName) {
        var place = getPlaceByAliasName(aliasName);

        if (place.getPhotoUrl() != null) {
            storageService.deleteFile(place.getPhotoUrl());
        }

        place.setPhotoUrl(null);
        placeRepository.save(place);

        return null;
    }

    @Override
    @Transactional
    public boolean delete(String aliasName) {
        return false;
    }


    public boolean delete(Long placeId) {

        var account = getCurrentAccount();

        var optionalPlace = placeRepository.findByIdAndPlaceOwner_Account_Id(placeId, account.getId());
        if (optionalPlace.isPresent()) {
            placeRepository.deleteById(placeId);
            placeElasticsearchRepository.deleteById(placeId);
            return true;
        }
        return false;
    }

    private Place getPlaceByAliasName(String aliasName) {
        return placeRepository.findByAliasName(aliasName).orElseThrow(() ->
                new RecordNotFoundException(aliasName));
    }

    private Account getCurrentAccount() {
        return accountService.getAccount().orElseThrow(AccountNotFoundException::new);
    }

}
