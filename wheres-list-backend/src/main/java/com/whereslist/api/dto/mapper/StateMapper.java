package com.whereslist.api.dto.mapper;

import org.springframework.stereotype.Component;

import com.whereslist.api.dto.StateDTO;
import com.whereslist.api.model.State;

@Component
public class StateMapper {

	public StateDTO toDTO(State state) {

		if (state == null) {
			return null;
		}

		return new StateDTO(state.getId(), state.getState());
	}

	public State toState(StateDTO stateDTO) {
		if (stateDTO == null) {
			return null;
		}
		State state = new State();
		if (stateDTO.id() != null) {
			state.setId(stateDTO.id());
		}
		if (stateDTO.state() != null) {
			state.setState(stateDTO.state());
		}
		return state;
	}

}
