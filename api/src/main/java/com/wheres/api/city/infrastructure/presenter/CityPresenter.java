package com.wheres.api.city.infrastructure.presenter;

import com.wheres.api.city.application.dto.CityDTO;
import com.wheres.api.city.domain.entity.City;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Locale;

@Component
public class CityPresenter {

    /**
     * Presents a single City entity as a CityResponseDTO.
     *
     * @param city The domain entity to be presented.
     * @return The corresponding DTO.
     */
    public CityDTO toDTO(City city) {
        if (city == null) {
            return null;
        }
        Locale currentUserLocale = LocaleContextHolder.getLocale();
        return new CityDTO(city.getId(), city.getName(currentUserLocale));
    }

    /**
     * Presents a list of City entities as a list of CityResponseDTOs.
     *
     * @param cities The list of domain entities to be presented.
     * @return The corresponding list of DTOs.
     */
    public List<CityDTO> toDTO(List<City> cities) {
        if (cities == null) {
            return List.of();
        }
        return cities.stream()
                .map(this::toDTO)
                .toList();
    }

}
