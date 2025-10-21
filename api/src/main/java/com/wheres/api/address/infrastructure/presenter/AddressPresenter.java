package com.wheres.api.address.infrastructure.presenter;

import com.wheres.api.address.application.dto.AddressResponseDTO;
import com.wheres.api.address.domain.entity.Address;
import com.wheres.api.city.application.dto.CityResponseDTO;
import com.wheres.api.country.application.dto.CountryResponseDTO;
import com.wheres.api.locality.application.dto.LocalityResponseDTO;
import com.wheres.api.neighborhood.application.dto.NeighborhoodResponseDTO;
import com.wheres.api.region.application.dto.RegionResponseDTO;
import com.wheres.api.street.application.dto.StreetResponseDTO;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Locale;

@Component
public class AddressPresenter {

    public AddressResponseDTO toDTO(Address address) {
        if (address == null) {
            return null;
        }
        Locale currentUserLocale = LocaleContextHolder.getLocale();
        var streetDTO = new StreetResponseDTO(address.getStreet().getName(), address.getStreet().getPostalCode().getCode());
        var neighborhoodDTO = new NeighborhoodResponseDTO(address.getStreet().getNeighborhood().getName());
        var localityDTO = new LocalityResponseDTO(address.getStreet().getLocality().getName());
        var cityDTO = new CityResponseDTO(address.getStreet().getCity().getName());
        var regionDTO = new RegionResponseDTO(address.getStreet().getCity().getRegion().getRegionCode(), address.getStreet().getCity().getRegion().getName(currentUserLocale));
        var countryDTO = new CountryResponseDTO(address.getStreet().getCity().getRegion().getCountry().getCountryCodeAlpha3(), address.getStreet().getCity().getRegion().getCountry().getCountryCodeAlpha2(), address.getStreet().getCity().getRegion().getCountry().getName(currentUserLocale));

        return new AddressResponseDTO(
                address.getId(),
                address.getNumber(),
                address.getUnitNumber(),
                streetDTO,
                neighborhoodDTO,
                localityDTO,
                cityDTO,
                regionDTO,
                countryDTO
        );
    }

    public List<AddressResponseDTO> toDTO(List<Address> addresses) {
        if (addresses == null) {
            return List.of();
        }
        return addresses.stream()
                .map(this::toDTO)
                .toList();
    }
}
