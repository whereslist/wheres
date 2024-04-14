package com.whereslist.api.nationality;

import org.springframework.stereotype.Component;

@Component
public class NationalityResponseMapper {

	public NationalityResponseDTO toDTO(Nationality nationality) {
		if (nationality == null) {
			return null;
		}

		return new NationalityResponseDTO(nationality.getId(), nationality.getName());

	}

}