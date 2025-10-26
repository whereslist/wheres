package com.wheres.api.region.infrastructure.presenter;

import com.wheres.api.region.application.dto.RegionDTO;
import com.wheres.api.region.application.dto.RegionResponseDTO;
import com.wheres.api.region.domain.entity.Region;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Locale;

@Component
public class RegionPresenter {

    /**
     * Presents a single Region entity as a RegionDTO.
     *
     * @param region The domain entity to be presented.
     * @return The corresponding DTO.
     */
    public RegionDTO toDTO(Region region) {
        if (region == null) {
            return null;
        }
        Locale currentUserLocale = LocaleContextHolder.getLocale();
        return new RegionDTO(region.getRegionCode(), region.getName(currentUserLocale));
    }

    /**
     * Presents a list of Region entities as a list of RegionDTO.
     *
     * @param regions The list of domain entities to be presented.
     * @return The corresponding list of DTOs.
     */
    public List<RegionDTO> toDTO(List<Region> regions) {
        if (regions == null) {
            return List.of();
        }
        return regions.stream()
                .map(this::toDTO)
                .toList();
    }

    public RegionResponseDTO toResponseDTO(Region region) {
        if (region == null) {
            return null;
        }
        Locale currentUserLocale = LocaleContextHolder.getLocale();
        return new RegionResponseDTO(region.getRegionCode(), region.getRegionShortCode(), region.getName(currentUserLocale));
    }

    public List<RegionResponseDTO> toResponseDTO(List<Region> regions) {
        if (regions == null) {
            return List.of();
        }
        return regions.stream()
                .map(this::toResponseDTO)
                .toList();
    }

}
