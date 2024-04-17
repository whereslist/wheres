package com.whereslist.api.state;

import org.springframework.stereotype.Component;

@Component
public class StateResponseMapper {

	public StateResponseDTO toDTO(State state) {

		if (state == null) {
			return null;
		}

		return new StateResponseDTO(state.getId(), state.getName());
	}

}
