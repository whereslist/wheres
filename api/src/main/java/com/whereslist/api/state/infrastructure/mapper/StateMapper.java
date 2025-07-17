package com.whereslist.api.state.infrastructure.mapper;

import com.whereslist.api.country.infrastructure.mapper.CountryMapper;
import com.whereslist.api.state.application.dto.StateResponseDTO;
import com.whereslist.api.state.domain.entity.State;
import com.whereslist.api.state.infrastructure.persistence.StateEntity;
import com.whereslist.api.translation.infrastructure.mapper.TextMapper;
import org.springframework.stereotype.Component;

@Component
public class StateMapper {

    public static State toDomain(StateEntity entity) {
        if (entity == null) {
            return null;
        }

        var state = new State();

        if (entity.getId() != null) {
            state.setId(entity.getId());
        }
        if (entity.getTextEntity() != null) {
            var text = TextMapper.toDomain(entity.getTextEntity());
            state.setText(text);
        }
        if (entity.getCountryEntity() != null) {
            var country = CountryMapper.toDomain(entity.getCountryEntity());
            state.setCountry(country);
        }
        if (entity.getName() != null) {
            state.setName(entity.getName());
        }

        return state;
    }

    public static StateResponseDTO toDTO(State state) {

        if (state == null) {
            return null;
        }

        return new StateResponseDTO(state.getId(), state.getName());
    }

}
