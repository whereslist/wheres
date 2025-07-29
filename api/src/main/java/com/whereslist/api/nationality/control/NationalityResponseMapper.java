package com.whereslist.api.nationality.control;

import com.whereslist.api.nationality.boundary.NationalityResponseDTO;
import com.whereslist.api.nationality.entity.Nationality;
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