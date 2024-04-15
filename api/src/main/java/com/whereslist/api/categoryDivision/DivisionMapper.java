package com.whereslist.api.categoryDivision;

import org.springframework.stereotype.Component;

@Component
public class DivisionMapper {

	public DivisionDTO toDTO(Division division) {

		if (division == null) {
			return null;
		}

		return new DivisionDTO(division.getId(), division.getName());
	}

	public Division toDivision(DivisionDTO divisionDTO) {
		if (divisionDTO == null) {
			return null;
		}
		Division division = new Division();
		if (divisionDTO.id() != null) {
			division.setId(divisionDTO.id());
		}
		if (divisionDTO.name() != null) {
			division.setName(divisionDTO.name());
		}
		return division;
	}

}
