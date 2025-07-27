package com.wheres.api.nationality.infrastructure.presenter;

import com.wheres.api.nationality.application.dto.NationalityDTO;
import com.wheres.api.nationality.domain.entity.Nationality;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Locale;

@Component
public class NationalityPresenter {

    public NationalityDTO toDTO(Nationality nationality) {
        if (nationality == null) {
            return null;
        }
        Locale currentUserLocale = LocaleContextHolder.getLocale();
        return new NationalityDTO(nationality.getId(), nationality.getName(currentUserLocale));
    }

    public List<NationalityDTO> toDTO(List<Nationality> nationalities) {
        if (nationalities == null || nationalities.isEmpty()) {
            return List.of();
        }
        return nationalities.stream()
                .map(this::toDTO)
                .toList();
    }
}
