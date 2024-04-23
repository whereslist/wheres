package com.whereslist.api.person;

import java.util.Map;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.whereslist.api.shared.exception.ElementAlreadyPresentException;
import com.whereslist.api.shared.exception.ElementNotFoundException;
import com.whereslist.api.shared.exception.RecordNotFoundException;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

@RestController
@RequestMapping("/api")
public class PersonController {

	private final PersonService personService;
	private final PersonResponseMapper personResponseMapper;

	public PersonController(PersonService personService, PersonResponseMapper personResponseMapper) {
		this.personService = personService;
		this.personResponseMapper = personResponseMapper;
	}

	@GetMapping("/public/persons/by-alias/{aliasName}")
	public Optional<Person> findByAliasName(String aliasName) {
		return personService.findByAliasName(aliasName);
	}

	@GetMapping("/auth/persons/current")
	public PersonResponseDTO getPerson() {
		return personService.getPerson().map(personResponseMapper::toDTO)
				.orElseThrow(() -> new RecordNotFoundException("Person"));
	}

	@GetMapping("/public/persons/is-alias/{aliasName}")
	public boolean isAliasNameExists(@PathVariable @NotBlank String aliasName) {
		return personService.findByAliasName(aliasName).isPresent();
	}

	@PatchMapping("/auth/persons/patch-basic-information")
	public ResponseEntity<Void> patchBasicInformation(@RequestBody Map<String, Object> updates) {
		try {
			personService.updateBasicInformation(updates);
			return ResponseEntity.ok().build();
		} catch (RecordNotFoundException e) {
			return ResponseEntity.notFound().build();
		} catch (ElementNotFoundException e) {
			return ResponseEntity.badRequest().build();
		}
	}

	@PatchMapping("/auth/persons/patch-alias")
	public ResponseEntity<Void> patchUsername(@RequestBody @Valid AliasNameRequestDTO aliasNameRequestDTO) {
		try {
			personService.updateAlias(aliasNameRequestDTO.aliasName());
			return ResponseEntity.ok().build();
		} catch (RecordNotFoundException e) {
			return ResponseEntity.notFound().build();
		} catch (ElementAlreadyPresentException e) {
			return ResponseEntity.status(HttpStatus.CONFLICT).build();
		}
	}

}
