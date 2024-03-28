package com.whereslist.api.state;

import org.springframework.stereotype.Component;

@Component
public class StateMapper {

	public StateDTO toDTO(State state) {

		if (state == null) {
			return null;
		}

		return new StateDTO(state.getId(), state.getName());
	}

	public State toState(StateDTO stateDTO) {
		if (stateDTO == null) {
			return null;
		}
		State state = new State();
		if (stateDTO.id() != null) {
			state.setId(stateDTO.id());
		}
		if (stateDTO.name() != null) {
			state.setName(stateDTO.name());
		}
		return state;
	}

}
