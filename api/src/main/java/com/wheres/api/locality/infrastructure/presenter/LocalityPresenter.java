package com.wheres.api.locality.infrastructure.presenter;

import com.wheres.api.locality.application.dto.LocalityDTO;
import com.wheres.api.locality.domain.entity.Locality;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Locale;

@Component
public class LocalityPresenter {

    public LocalityDTO toDTO(Locality locality) {
        if (locality == null) {
            return null;
        }
        Locale currentUserLocale = LocaleContextHolder.getLocale();
        return new LocalityDTO(locality.getId(), locality.getName(currentUserLocale));
    }

    public List<LocalityDTO> toDTO(List<Locality> localities) {
        if (localities == null || localities.isEmpty()) {
            return List.of();
        }
        return localities.stream()
                .map(this::toDTO)
                .toList();
    }

}
