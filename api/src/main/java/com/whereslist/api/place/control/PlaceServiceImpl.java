package com.whereslist.api.place.control;

import com.whereslist.api.account.boundary.AccountService;
import com.whereslist.api.account.entity.Account;
import com.whereslist.api.account.entity.Role;
import com.whereslist.api.address.boundary.AddressService;
import com.whereslist.api.address.entity.Address;
import com.whereslist.api.alias.boundary.AliasRequestDTO;
import com.whereslist.api.alias.boundary.AliasService;
import com.whereslist.api.alias.entity.Alias;
import com.whereslist.api.alias.entity.AliasType;
import com.whereslist.api.category.CategoryService;
import com.whereslist.api.category.entity.Category;
import com.whereslist.api.city.entity.City;
import com.whereslist.api.closedDays.control.ClosedDayRequestMapper;
import com.whereslist.api.closedDays.entity.ClosedDay;
import com.whereslist.api.elasticsearch.place.PlaceElasticsearchRepository;
import com.whereslist.api.openingHour.boundary.OpeningHourService;
import com.whereslist.api.openingHour.boundary.OpeningHoursByDayResponseDTO;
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
import com.whereslist.api.shared.util.LocaleUtil;
import com.whereslist.api.upload.boundary.StorageService;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.multipart.MultipartFile;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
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

        Place place = placeRepository.findByAliasName(aliasName).orElseThrow(() ->
                new RecordNotFoundException(aliasName));

        String localeFull = LocaleUtil.getLocaleFull();
        String defaultLocale = LocaleUtil.DEFAULT_LOCALE;

        Category category = localeFull.equals(defaultLocale)
                ? categoryService.findById(place.getCategory().getId())
                : categoryService.getByLanguageAndCategoryId(localeFull, place.getCategory().getId());

        boolean isOpen = isOpen(place.getId());

        OpeningHoursByDayResponseDTO openingHoursByDayResponseDTO = openingHourResponseMapper.
                toDTO(place.getInformation().getWeeklyClosedDays(), place.getInformation().getWeeklyOpeningHours());

        return placeResponseMapper.toDTO(place, category, isOpen, openingHoursByDayResponseDTO);
    }

    @Override
    public boolean isAliasNameExists(String aliasName) {
        return placeRepository.findByAliasName(aliasName).isPresent();
    }

    @Override
    public Optional<Place> findById(Long placeId) {
        return placeRepository.findById(placeId);
    }

    @Override
    public boolean isOpen(Long placeId) {
        Optional<City> optionalCity = placeRepository.findCityByPlaceId(placeId);

        if (optionalCity.isPresent()) {

            String timeZone = optionalCity.get().getTimeZone().getName();
            ZonedDateTime nowInPlaceTimezone = ZonedDateTime.now(ZoneId.of(timeZone));
            DayOfWeek dayOfWeek = nowInPlaceTimezone.getDayOfWeek();

            Optional<ClosedDay> optionalClosedDay = placeRepository.findClosedDayByPlaceIdAndDayOfWeek(placeId, dayOfWeek.getValue());

            if (optionalClosedDay.isPresent()) {
                return false;
            }

            Optional<OpeningHour> optionalOpeningHour = placeRepository.findOpeningHourByPlaceIdAndDayOfWeek(placeId, dayOfWeek.getValue());
            if (optionalOpeningHour.isPresent()) {
                OpeningHour openingHour = optionalOpeningHour.get();

                LocalTime openingTime = openingHour.getOpeningTime();
                LocalTime closingTime = openingHour.getClosingTime();
                LocalTime nowLocalTime = nowInPlaceTimezone.toLocalTime();
                return nowLocalTime.isAfter(openingTime) && nowLocalTime.isBefore(closingTime);
            }
        }

        return false;
    }

    @Override
    public List<Place> getPlacesByPlaceOwner() {
        Account account = getCurrentAccount();
        return placeRepository.findAllByPlaceOwner_Account_Id(account.getId());
    }

    @Override
    public List<OpeningHour> getOpeningHoursByPlaceId(Long placeId) {
        return placeRepository.findOpeningHoursByPlaceId(placeId);
    }

    @Override
    public List<ClosedDay> getClosedDaysByPlaceId(Long placeId) {
        return placeRepository.findClosedDaysByPlaceId(placeId);
    }

    @Override
    public Optional<City> findCityByPlaceId(Long placeId) {
        return placeRepository.findCityByPlaceId(placeId);
    }

    @Override
    public Address getAddressByPlaceId(Long placeId) {
        return placeRepository.findAddressByPlaceId(placeId);
    }

    @Override
    public Category getCategoryByPlaceId(Long placeId) {
        return placeRepository.findCategoryByPlaceId(placeId);
    }

    @Override
    public String getPhotoUrlByPlaceId(Long placeId) {
        String photoUrl = placeRepository.findPhotoUrlByPlaceId(placeId);
        return storageService.load(photoUrl);
    }

    @Override
    @Transactional
    public void create(PlaceCreateRequestDTO placeCreateRequestDTO) {

        Account account = getCurrentAccount();

        Alias alias = aliasService
                .create(new AliasRequestDTO(placeCreateRequestDTO.placeAlias(), AliasType.PLACE.getValue()));

        Address address = addressService.create(placeCreateRequestDTO.address());

        Category category = categoryService.findById(placeCreateRequestDTO.categoryId());

        List<OpeningHour> openingHours = placeCreateRequestDTO.openingHours() != null
                ? placeCreateRequestDTO.openingHours().stream()
                .map(openingHourService::create).toList()
                : new ArrayList<>(1);

        List<ClosedDay> closedDays = placeCreateRequestDTO.closedDays() != null
                ? placeCreateRequestDTO.closedDays().stream()
                .map(closedDayRequestMapper::toClosedDay).toList()
                : new ArrayList<>(1);

        Place place = placeRequestMapper.toPlace(placeCreateRequestDTO, alias, address, category, openingHours, closedDays);

        placeOwnerService.findPlaceOwnerByAccount(account).ifPresentOrElse(
                place::setPlaceOwner, () ->
                {
                    accountService.updateRole(account, Role.ROLE_PLACE_OWNER);
                    PlaceOwner newPlaceOwner = new PlaceOwner();
                    accountService.refreshUserDetail(account.getUsername());
                    newPlaceOwner.setAccount(account);
                    place.setPlaceOwner(newPlaceOwner);
                }
        );

        Place newPlace = placeRepository.save(place);
        placeElasticsearchRepository.save(this.placeRequestMapper.toPlaceDocument(newPlace));
    }

    @Override
    @Transactional
    public void updateName(Long placeId, String name) {
        Place place = placeRepository.findById(placeId).orElseThrow(() -> new RecordNotFoundException(placeId));
        place.setName(name);
        Place placeUpdated = placeRepository.save(place);
        placeElasticsearchRepository.save(this.placeRequestMapper.toPlaceDocument(placeUpdated));
    }

    @Override
    @Transactional
    public void updateAlias(Long placeId, String aliasName) {

        if (isAliasNameExists(aliasName)) {
            throw new ElementAlreadyPresentException(aliasName);
        }

        Place place = placeRepository.findById(placeId).orElseThrow(() -> new RecordNotFoundException(placeId));

        place.getAlias().setAliasName(aliasName);
        Place placeUpdated = placeRepository.save(place);
        placeElasticsearchRepository.save(this.placeRequestMapper.toPlaceDocument(placeUpdated));
    }

    @Override
    @Transactional
    public void updateFilter(Long placeId, FilterRequestDTO filterRequestDTO) {
        Place place = placeRepository.findById(placeId).orElseThrow(() -> new RecordNotFoundException(placeId));

        place.getFilter().setCommercial(filterRequestDTO.isCommercial());
        place.getFilter().setMobile(filterRequestDTO.isMobile());
        place.getFilter().setNature(filterRequestDTO.isNature());
        place.getFilter().setResidence(filterRequestDTO.isResidence());
        place.getFilter().setPublicSpace(filterRequestDTO.isPublicSpace());

        Place placeUpdated = placeRepository.save(place);
        placeElasticsearchRepository.save(this.placeRequestMapper.toPlaceDocument(placeUpdated));
    }

    @Override
    @Transactional
    public void updateCategory(Long placeId, Long categoryId) {
        Place place = placeRepository.findById(placeId).orElseThrow(() -> new RecordNotFoundException(placeId));
        Category category = categoryService.findById(categoryId);
        place.setCategory(category);
        Place placeUpdated = placeRepository.save(place);
        placeElasticsearchRepository.save(this.placeRequestMapper.toPlaceDocument(placeUpdated));
    }

    @Override
    @Transactional
    public String uploadPhoto(Long placeId, MultipartFile file) {

        if (!storageService.isFileValid(file)) {
            return removePhoto(placeId);
        }

        String fileName = storageService.uploadFile(file);

        placeRepository.findById(placeId).ifPresent(place -> {
            place.setPhotoUrl(fileName);
            placeRepository.save(place);
        });
        return storageService.load(fileName);
    }

    @Override
    @Transactional
    public String removePhoto(Long placeId) {
        placeRepository.findById(placeId).ifPresent(place -> {
            place.setPhotoUrl(null);
            placeRepository.save(place);
        });
        return null;
    }

    @Override
    @Transactional
    public boolean delete(Long placeId) {

        Account account = getCurrentAccount();

        Optional<Place> optionalPlace = placeRepository.findByIdAndPlaceOwner_Account_Id(placeId, account.getId());
        if (optionalPlace.isPresent()) {
            placeRepository.deleteById(placeId);
            placeElasticsearchRepository.deleteById(placeId);
            return true;
        }
        return false;
    }

    private Account getCurrentAccount() {
        return accountService.getAccount().orElseThrow(AccountNotFoundException::new);
    }

}
