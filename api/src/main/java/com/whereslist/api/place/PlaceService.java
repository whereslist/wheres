package com.whereslist.api.place;

import com.whereslist.api.account.Account;
import com.whereslist.api.account.AccountService;
import com.whereslist.api.account.Role;
import com.whereslist.api.address.Address;
import com.whereslist.api.address.AddressService;
import com.whereslist.api.alias.Alias;
import com.whereslist.api.alias.AliasRequestDTO;
import com.whereslist.api.alias.AliasService;
import com.whereslist.api.alias.AliasType;
import com.whereslist.api.category.Category;
import com.whereslist.api.category.CategoryService;
import com.whereslist.api.city.City;
import com.whereslist.api.closedDays.ClosedDay;
import com.whereslist.api.closedDays.ClosedDayRequestMapper;
import com.whereslist.api.openingHour.OpeningHour;
import com.whereslist.api.openingHour.OpeningHourService;
import com.whereslist.api.placeOwner.PlaceOwner;
import com.whereslist.api.placeOwner.PlaceOwnerService;
import com.whereslist.api.shared.exception.RecordNotFoundException;
import com.whereslist.api.timezone.TimeZone;
import jakarta.transaction.Transactional;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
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
        return placeRepository.findAllByPlaceOwner_Account_Id(account.getId());
    }

    public Address getAddressByPlaceId(Long placeId) {
        return placeRepository.findAddressByPlaceId(placeId);
    }

    public Optional<City> getCityByPlaceId(Long placeId) {
        return placeRepository.findCityByPlaceId(placeId);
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

    public boolean isOpen(Long placeId) {
        Optional<City> optionalCity = placeRepository.findCityByPlaceId(placeId);

        if (optionalCity.isPresent()) {
            //System.out.println("Entrei na cidade " + optionalCity.get().getName());
            String timeZone = optionalCity.get().getTimeZone().getName();
            //System.out.println("Time zone da cidade " + timeZone);
            ZonedDateTime nowInPlaceTimezone = ZonedDateTime.now(ZoneId.of(timeZone));
            //System.out.println("Time zone do lugar " + nowInPlaceTimezone);
            //System.out.println("Zone id do time zone " + ZoneId.of(timeZone));
            DayOfWeek dayOfWeek = nowInPlaceTimezone.getDayOfWeek();
            //System.out.println("Dia da semana do time zone do lugar " + dayOfWeek);

            Optional<ClosedDay> optionalClosedDay = placeRepository.findClosedDayByPlaceIdAndDayOfWeek(placeId, dayOfWeek.getValue());
            if (optionalClosedDay.isPresent()) {
                //System.out.println("Está fechado");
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

    @Transactional
    public boolean delete(@NonNull Long placeId) {
        Account account = accountService.getAccount().orElseThrow(() -> new RecordNotFoundException("Account"));
        Optional<Place> optionalPlace = placeRepository.findByIdAndPlaceOwner_Account_Id(placeId, account.getId());
        if (optionalPlace.isPresent()) {
            placeRepository.deleteById(placeId);
            placeElasticsearchRepository.deleteById(placeId);
            return true;
        }
        return false;
    }
}
