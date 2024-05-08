package com.whereslist.api.person;

import org.springframework.stereotype.Component;

@Component
public class PersonResponseMapper {

	public PersonResponseDTO toDTO(Person person) {
		if (person == null) {
			return null;
		}
		return new PersonResponseDTO(person.getId(), person.getName(), person.getAlias().getAliasName(),
				person.getDescription(), person.getCreatedAt(), person.getExpiresAt());
	}

}
