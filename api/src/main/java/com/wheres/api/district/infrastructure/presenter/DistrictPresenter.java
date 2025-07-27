package com.wheres.api.district.infrastructure.presenter;

import com.wheres.api.district.application.dto.DistrictDTO;
import com.wheres.api.district.domain.entity.District;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Locale;

@Component
public class DistrictPresenter {

    public DistrictDTO toDTO(District district) {
        if (district == null) {
            return null;
        }
        Locale currentUserLocale = LocaleContextHolder.getLocale();
        return new DistrictDTO(district.getId(), district.getName(currentUserLocale));
    }

    public List<DistrictDTO> toDTO(List<District> districts) {
        if (districts == null || districts.isEmpty()) {
            return List.of();
        }
        return districts.stream()
                .map(this::toDTO)
                .toList();
    }

}
