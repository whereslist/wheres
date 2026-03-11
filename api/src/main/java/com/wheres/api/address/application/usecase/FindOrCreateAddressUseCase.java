package com.wheres.api.address.application.usecase;

import com.wheres.api.address.application.dto.NewAddressDTO;
import com.wheres.api.address.domain.entity.Address;
import com.wheres.api.address.domain.repository.AddressRepository;
import com.wheres.api.city.application.usecase.FindOrCreateCityUseCase;
import com.wheres.api.city.domain.entity.City;
import com.wheres.api.city.domain.repository.CityRepository;
import com.wheres.api.country.domain.repository.CountryRepository;
import com.wheres.api.locality.domain.repository.LocalityRepository;
import com.wheres.api.neighborhood.domain.repository.NeighborhoodRepository;
import com.wheres.api.postalCode.domain.repository.PostalCodeRepository;
import com.wheres.api.region.domain.entity.Region;
import com.wheres.api.region.domain.repository.RegionRepository;
import com.wheres.api.shared.exception.RecordNotFoundException;
import com.wheres.api.street.application.usecase.FindOrCreateStreetUseCase;
import com.wheres.api.street.domain.entity.Street;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
public class FindOrCreateAddressUseCase {
    private final AddressRepository addressRepository;
    private final CountryRepository countryRepository;
    private final RegionRepository regionRepository;
    private final FindOrCreateCityUseCase findOrCreateCityUseCase;
    private final CityRepository cityRepository;
    private final FindOrCreateStreetUseCase findOrCreateStreetUseCase;
    private final PostalCodeRepository postalCodeRepository;
    private final NeighborhoodRepository neighborhoodRepository;
    private final LocalityRepository localityRepository;

    public FindOrCreateAddressUseCase(AddressRepository addressRepository,
                                      CountryRepository countryRepository,
                                      RegionRepository regionRepository,
                                      FindOrCreateCityUseCase findOrCreateCityUseCase,
                                      CityRepository cityRepository,
                                      FindOrCreateStreetUseCase findOrCreateStreetUseCase,
                                      PostalCodeRepository postalCodeRepository,
                                      NeighborhoodRepository neighborhoodRepository,
                                      LocalityRepository localityRepository
    ) {
        this.addressRepository = addressRepository;
        this.countryRepository = countryRepository;
        this.regionRepository = regionRepository;
        this.findOrCreateCityUseCase = findOrCreateCityUseCase;
        this.cityRepository = cityRepository;
        this.findOrCreateStreetUseCase = findOrCreateStreetUseCase;
        this.postalCodeRepository = postalCodeRepository;
        this.neighborhoodRepository = neighborhoodRepository;
        this.localityRepository = localityRepository;
    }

    @Transactional
    public Address execute(NewAddressDTO dto) {
        validateRequiredGeoFields(dto);

        var country = countryRepository.findByCountryCode(dto.countryCode())
                .orElseThrow(() -> new RecordNotFoundException(dto.countryCode()));

        Region region = null;
        if (dto.regionCode() != null && country != null) {
            region = regionRepository.findByRegionCodeAndCountry(dto.regionCode(), country)
                    .orElseThrow(() -> new RecordNotFoundException(dto.regionCode()));
        }

        City city = null;
        // If region was provided, create/find the city in that region.
        if (dto.cityName() != null && region != null) {
            city = findOrCreateCityUseCase.execute(
                    dto.cityName(),
                    region,
                    dto.latitude(),
                    dto.longitude()
            );
        }
        if (city == null && dto.cityName() != null) {
            var existingCity = cityRepository.findByNameIgnoreCase(dto.cityName());
            if (existingCity.isPresent()) {
                city = existingCity.get();
                region = city.getRegion();
            }
        }

        Street street = null;
        if (dto.streetName() != null && city != null) {
            street = findOrCreateStreetUseCase.execute(dto.streetName(), city);
        }

        String geocodedAddress = normalizeAddress(dto.formattedAddress());
        String displayAddress = normalizeAddress(dto.displayAddress());
        if (displayAddress == null) {
            displayAddress = geocodedAddress;
        }

        var address = Address.builder()
                .country(country)
                .street(street)
                .region(region)
                .latitude(dto.latitude())
                .longitude(dto.longitude())
                .displayAddress(displayAddress)
                .formattedAddress(geocodedAddress)
                .number(dto.number())
                .unitNumber(dto.unitNumber())
                .build();

        return this.addressRepository.save(address);
    }

    private void validateRequiredGeoFields(NewAddressDTO dto) {
        if (dto == null) {
            throw new IllegalArgumentException("address payload is required");
        }
        if (dto.countryCode() == null || dto.countryCode().isBlank()) {
            throw new IllegalArgumentException("countryCode is required");
        }
        if (dto.latitude() == null || dto.longitude() == null) {
            throw new IllegalArgumentException("latitude and longitude are required");
        }
        double lat = dto.latitude().doubleValue();
        double lon = dto.longitude().doubleValue();
        if (lat < -90 || lat > 90) {
            throw new IllegalArgumentException("latitude must be between -90 and 90");
        }
        if (lon < -180 || lon > 180) {
            throw new IllegalArgumentException("longitude must be between -180 and 180");
        }
        if (dto.formattedAddress() == null || dto.formattedAddress().isBlank()) {
            throw new IllegalArgumentException("formattedAddress is required");
        }
    }

    private String normalizeAddress(String address) {
        if (address == null) {
            return null;
        }
        String normalized = address.trim();
        return normalized.isEmpty() ? null : normalized;
    }
}
