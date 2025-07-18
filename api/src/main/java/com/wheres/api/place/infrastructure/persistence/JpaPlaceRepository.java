package com.wheres.api.place.infrastructure.persistence;

import com.wheres.api.account.boundary.AccountService;
import com.wheres.api.account.entity.Account;
import com.wheres.api.account.entity.Role;
import com.wheres.api.address.domain.entity.Address;
import com.wheres.api.address.domain.repository.AddressRepository;
import com.wheres.api.alias.domain.repository.AliasRepository;
import com.wheres.api.category.domain.entity.Category;
import com.wheres.api.category.domain.repository.CategoryRepository;
import com.wheres.api.openingHour.domain.entity.ClosedDay;
import com.wheres.api.openingHour.domain.entity.OpeningHour;
import com.wheres.api.openingHour.domain.repository.OpeningHourRepository;
import com.wheres.api.openingHour.infrastructure.persistence.ClosedDayEntity;
import com.wheres.api.place.application.dto.FilterRequestDTO;
import com.wheres.api.place.application.dto.PlaceCreateRequestDTO;
import com.wheres.api.place.domain.entity.Place;
import com.wheres.api.place.domain.repository.PlaceRepository;
import com.wheres.api.place.infrastructure.mapper.PlaceMapper;
import com.wheres.api.placeOwner.domain.repository.PlaceOwnerRepository;
import com.wheres.api.placeOwner.infrastructure.persistence.PlaceOwnerEntity;
import com.wheres.api.search.infrastructure.persistence.SpringDataPlaceSearchRepository;
import com.wheres.api.shared.exception.AccountNotFoundException;
import com.wheres.api.shared.exception.ElementAlreadyPresentException;
import com.wheres.api.shared.exception.RecordNotFoundException;
import com.wheres.api.upload.boundary.StorageService;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Validated
@Service
public class JpaPlaceRepository implements PlaceRepository {
    private final SpringDataPlaceRepository springDataPlaceRepository;
    private final SpringDataPlaceSearchRepository springDataPlaceSearchRepository;
    private final AliasRepository aliasRepository;
    private final AddressRepository addressRepository;
    private final CategoryRepository categoryRepository;
    private final OpeningHourRepository openingHourRepository;
    private final AccountService accountService;
    private final PlaceOwnerRepository placeOwnerRepository;
    private final StorageService storageService;
    private final PlaceMapper placeMapper;

    public JpaPlaceRepository(SpringDataPlaceRepository springDataPlaceRepository,
                              SpringDataPlaceSearchRepository springDataPlaceSearchRepository,
                              AliasRepository aliasRepository,
                              AddressRepository addressRepository,
                              CategoryRepository categoryRepository,
                              OpeningHourRepository openingHourRepository,
                              AccountService accountService,
                              PlaceOwnerRepository placeOwnerRepository,
                              StorageService storageService,
                              PlaceMapper placeMapper) {
        this.springDataPlaceRepository = springDataPlaceRepository;
        this.springDataPlaceSearchRepository = springDataPlaceSearchRepository;
        this.aliasRepository = aliasRepository;
        this.addressRepository = addressRepository;
        this.categoryRepository = categoryRepository;
        this.openingHourRepository = openingHourRepository;
        this.accountService = accountService;
        this.placeOwnerRepository = placeOwnerRepository;
        this.storageService = storageService;
        this.placeMapper = placeMapper;
    }

    @Override
    public Optional<Place> findByAliasName(String aliasName) {
        return Optional.ofNullable(getPlaceByAliasName(aliasName));
    }

    @Override
    public Place getPlaceByAliasName(String aliasName) {
        return springDataPlaceRepository.findByAliasName(aliasName)
                .map(placeMapper::toDomain)
                .orElseThrow(() -> new RecordNotFoundException(aliasName));
    }

    @Override
    public boolean isOpen(String aliasName) {
        return Optional.ofNullable(getPlaceByAliasName(aliasName))
                .map(Place::isOpen)
                .orElse(false);
    }

    @Override
    public List<Place> getPlacesByPlaceOwner() {
        var account = getCurrentAccount();
        return springDataPlaceRepository
                .findAllByPlaceOwner_Account_Id(account.getId())
                .stream()
                .map(placeMapper::toDomain)
                .toList();
    }

    @Override
    public List<OpeningHour> getOpeningHoursByPlace(String aliasName) {
        var place = getPlaceByAliasName(aliasName);
        return place.getWeeklyOpeningHours().getOpeningHours();
    }

    @Override
    public List<ClosedDay> getClosedDaysByPlace(String aliasName) {
        var place = getPlaceByAliasName(aliasName);
        return place.getWeeklyOpeningHours().getClosedDays();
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
    public void save(PlaceCreateRequestDTO placeCreateRequestDTO) {

        var account = getCurrentAccount();

        var closedDays = placeCreateRequestDTO.closedDays() != null
                ? placeCreateRequestDTO.closedDays().stream()
                .map(closedDayRequestMapper::toClosedDay).toList()
                : new ArrayList<ClosedDayEntity>(1);

        var place = placeMapper.toPlace(placeCreateRequestDTO, alias, address, category, openingHours, closedDays);

        // placeOwnerRepository.findPlaceOwnerByAccount(account)
        //        .ifPresentOrElse(
        //                place::setPlaceOwner, () -> {
        //                    accountService.updateRole(account, Role.ROLE_PLACE_OWNER);
        //                    var newPlaceOwner = new PlaceOwnerEntity();
        //                    accountService.refreshUserDetail(account.getUsername());
        //                   newPlaceOwner.setAccount(account);
        //                   place.setPlaceOwner(newPlaceOwner);
        //               }
        //       );

        var newPlace = springDataPlaceRepository.save(place);
    }

    @Override
    @Transactional
    public void updateName(String aliasName, String name) {
        var place = getPlaceByAliasName(aliasName);
        place.setName(name);
        springDataPlaceRepository.save(placeMapper.toEntity(place));
    }

    @Override
    public void updateDescription(String aliasName, String description) {
        var place = getPlaceByAliasName(aliasName);
        place.setDescription(description);
        var placeUpdated = springDataPlaceRepository.save(placeMapper.toEntity(place));
    }

    @Override
    @Transactional
    public void updateAlias(String aliasName, String aliasNameUpdated) {
        var isAliasNameExists = aliasRepository.isAliasNameExists(aliasNameUpdated);
        if (isAliasNameExists) {
            throw new ElementAlreadyPresentException(aliasNameUpdated);
        }
        var place = getPlaceByAliasName(aliasName);
        place.getAlias().setAliasName(aliasNameUpdated);
        var placeUpdated = springDataPlaceRepository.save(placeMapper.toEntity(place));
    }

    @Override
    @Transactional
    public void updateFilter(String aliasName, FilterRequestDTO filterRequestDTO) {
        var place = getPlaceByAliasName(aliasName);
        place.getPlaceFilter().setCommercial(filterRequestDTO.isCommercial());
        place.getPlaceFilter().setMobile(filterRequestDTO.isMobile());
        place.getPlaceFilter().setNature(filterRequestDTO.isNature());
        place.getPlaceFilter().setResidence(filterRequestDTO.isResidence());
        place.getPlaceFilter().setPublicSpace(filterRequestDTO.isPublicSpace());
        var placeUpdated = springDataPlaceRepository.save(placeMapper.toEntity(place));
    }

    @Override
    @Transactional
    public void updateCategory(String aliasName, Category category) {
        var place = getPlaceByAliasName(aliasName);
        place.setCategory(category);
        var placeUpdated = springDataPlaceRepository.save(placeMapper.toEntity(place));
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
        springDataPlaceRepository.save(placeMapper.toEntity(place));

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
        springDataPlaceRepository.save(placeMapper.toEntity(place));
        return null;
    }

    @Override
    @Transactional
    public boolean delete(String aliasName) {
        return false;
    }

    private Account getCurrentAccount() {
        return accountService.getAccount().orElseThrow(AccountNotFoundException::new);
    }

}
