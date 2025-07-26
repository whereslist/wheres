package com.wheres.api.nationality.infrastructure.presenter;

import com.wheres.api.nationality.application.dto.NationalityDTO;
import com.wheres.api.nationality.domain.entity.Nationality;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class NationalityPresenter {

    public NationalityDTO toDTO(Nationality nationality) {
        if (nationality == null) {
            return null;
        }

        return new NationalityDTO(nationality.getId(), nationality.getName());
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
