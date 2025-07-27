package com.wheres.api.state.infrastructure.presenter;

import com.wheres.api.state.application.dto.StateDTO;
import com.wheres.api.state.domain.entity.State;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Locale;

@Component
public class StatePresenter {

    /**
     * Presents a single State entity as a StateResponseDTO.
     *
     * @param state The domain entity to be presented.
     * @return The corresponding DTO.
     */
    public StateDTO toDTO(State state) {
        if (state == null) {
            return null;
        }
        Locale currentUserLocale = LocaleContextHolder.getLocale();
        return new StateDTO(state.getId(), state.getName(currentUserLocale));
    }

    /**
     * Presents a list of State entities as a list of StateResponseDTO.
     *
     * @param states The list of domain entities to be presented.
     * @return The corresponding list of DTOs.
     */
    public List<StateDTO> toDTO(List<State> states) {
        if (states == null) {
            return List.of();
        }
        return states.stream()
                .map(this::toDTO)
                .toList();
    }

}
