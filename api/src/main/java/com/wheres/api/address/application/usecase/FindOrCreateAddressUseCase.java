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

        var address = Address.builder()
                .country(country)
                .street(street)
                .region(region)
                .latitude(dto.latitude())
                .longitude(dto.longitude())
                .formattedAddress(dto.formattedAddress())
                .number(dto.number())
                .unitNumber(dto.unitNumber())
                .build();

        return this.addressRepository.save(address);
    }
}