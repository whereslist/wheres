package com.whereslist.api.person;

import com.whereslist.api.alias.AliasRequestDTO;
import com.whereslist.api.shared.exception.ElementAlreadyPresentException;
import com.whereslist.api.shared.exception.RecordNotFoundException;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class PersonController {

    private final PersonService personService;

    public PersonController(PersonService personService) {
        this.personService = personService;
    }

    @GetMapping("/public/persons/by-alias/{aliasName}")
    public PersonResponseDTO findByAliasName(@PathVariable @NotBlank String aliasName) {
        return personService.findByAliasName(aliasName);
    }

    @GetMapping("/auth/persons/current")
    public PersonResponseDTO getCurrentPerson() {
        return personService.getCurrentPerson();
    }

    @GetMapping("/auth/persons/current/alias-name")
    public String getAliasNameOfCurrentPerson() {
        return personService.getCurrentPerson().aliasName();
    }

    @PatchMapping("/auth/persons/patch-public-name")
    public ResponseEntity<Void> patchPublicName(HttpSession session, @RequestBody @Valid String publicName) {
        try {
            personService.updatePublicName(session, publicName);
            return ResponseEntity.ok().build();
        } catch (RecordNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PatchMapping("/auth/persons/patch-description")
    public ResponseEntity<Void> patchDescription(HttpSession session, @RequestBody @Valid String description) {
        try {
            personService.updateDescription(session, description);
            return ResponseEntity.ok().build();
        } catch (RecordNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PatchMapping("/auth/persons/patch-alias")
    public ResponseEntity<Void> patchAliasName(HttpSession session, @RequestBody @Valid AliasRequestDTO aliasNameRequestDTO) {
        try {
            personService.updateAlias(session, aliasNameRequestDTO.aliasName());
            return ResponseEntity.ok().build();
        } catch (RecordNotFoundException e) {
            return ResponseEntity.notFound().build();
        } catch (ElementAlreadyPresentException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
    }

}
