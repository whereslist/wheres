package com.wheres.api.country.infrastructure.presenter;

import com.wheres.api.country.application.dto.CountryDTO;
import com.wheres.api.country.application.dto.CountryResponseDTO;
import com.wheres.api.country.domain.entity.Country;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Locale;

@Component
public class CountryPresenter {

    /**
     * Presents a single Country entity as a CountryResponseDTO.
     *
     * @param country The domain entity to be presented.
     * @return The corresponding DTO.
     */
    public CountryDTO toDTO(Country country) {
        if (country == null) {
            return null;
        }
        Locale currentUserLocale = LocaleContextHolder.getLocale();
        return new CountryDTO(country.getCountryCode(), country.getName(currentUserLocale));
    }

    /**
     * Presents a list of Country entities as a list of CountryResponseDTO.
     *
     * @param countries The list of domain entities to be presented.
     * @return The corresponding list of DTOs.
     */
    public List<CountryDTO> toDTO(List<Country> countries) {
        if (countries == null) {
            return List.of();
        }
        return countries.stream()
                .map(this::toDTO)
                .toList();
    }

    /**
     * Presents a single Country entity as a CountryResponseDTO with country code.
     *
     * @param country The domain entity to be presented.
     * @return The corresponding DTO.
     */
    public CountryResponseDTO toResponseDTO(Country country) {
        if (country == null) {
            return null;
        }
        Locale currentUserLocale = LocaleContextHolder.getLocale();
        return new CountryResponseDTO(country.getCountryCode(), country.getCountryCodeAlpha2(), country.getName(currentUserLocale));
    }

    /**
     * Presents a list of Country entities as a list of CountryResponseDTO with country codes.
     *
     * @param countries The list of domain entities to be presented.
     * @return The corresponding list of DTOs.
     */
    public List<CountryResponseDTO> toResponseDTO(List<Country> countries) {
        if (countries == null) {
            return List.of();
        }
        return countries.stream()
                .map(this::toResponseDTO)
                .toList();
    }

}
