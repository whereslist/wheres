package com.whereslist.api.city.infrastructure.presenter;

import com.whereslist.api.city.application.dto.CityResponseDTO;
import com.whereslist.api.city.domain.entity.City;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class CityPresenter {

    /**
     * Presents a single City entity as a CityResponseDTO.
     *
     * @param city The domain entity to be presented.
     * @return The corresponding DTO.
     */
    public CityResponseDTO toDTO(City city) {
        if (city == null) {
            return null;
        }
        return new CityResponseDTO(city.getId(), city.getName());
    }

    /**
     * Presents a list of City entities as a list of CityResponseDTOs.
     *
     * @param cities The list of domain entities to be presented.
     * @return The corresponding list of DTOs.
     */
    public List<CityResponseDTO> toDTO(List<City> cities) {
        if (cities == null) {
            return List.of();
        }
        return cities.stream()
                .map(this::toDTO)
                .toList();
    }

}
