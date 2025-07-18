package com.wheres.api.country.infrastructure.presenter;

import com.wheres.api.country.application.dto.CountryResponseDTO;
import com.wheres.api.country.domain.entity.Country;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class CountryPresenter {

    /**
     * Presents a single Country entity as a CountryResponseDTO.
     *
     * @param country The domain entity to be presented.
     * @return The corresponding DTO.
     */
    public CountryResponseDTO toDTO(Country country) {
        if (country == null) {
            return null;
        }
        return new CountryResponseDTO(country.getId(), country.getName());
    }

    /**
     * Presents a list of Country entities as a list of CountryResponseDTO.
     *
     * @param countries The list of domain entities to be presented.
     * @return The corresponding list of DTOs.
     */
    public List<CountryResponseDTO> toDTO(List<Country> countries) {
        if (countries == null) {
            return List.of();
        }
        return countries.stream()
                .map(this::toDTO)
                .toList();
    }

}
