package com.whereslist.api.person.boundary;

import com.whereslist.api.alias.application.dto.AliasNameRequestDTO;
import com.whereslist.api.shared.application.dto.DescriptionRequestDTO;
import com.whereslist.api.shared.application.dto.NameRequestDTO;
import com.whereslist.api.shared.validation.annotation.ValidImageFile;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api")
public class PersonController {
    private final PersonRepository personService;

    public PersonController(PersonRepository personService) {
        this.personService = personService;
    }

    @GetMapping("/public/persons/by-alias/{aliasName}")
    public PersonProfileResponseDTO findByAliasName(@PathVariable @NotBlank String aliasName) {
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
    public ResponseEntity<Void> patchPublicName(@RequestBody(required = false) @Valid NameRequestDTO nameRequestDTO) {
        personService.updateName(null, nameRequestDTO.name());
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/auth/persons/patch-description")
    public ResponseEntity<Void> patchDescription(@RequestBody(required = false) DescriptionRequestDTO descriptionRequestDTO) {
        personService.updateDescription(null, descriptionRequestDTO.description());
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/auth/persons/patch-alias")
    public ResponseEntity<Void> patchAliasName(@RequestBody(required = false) @Valid AliasNameRequestDTO aliasNameRequestDTO) {
        personService.updateAlias(null, aliasNameRequestDTO.aliasName());
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/protected/persons/{aliasName}/upload-photo")
    public ResponseEntity<String> uploadPhoto(@PathVariable @NotBlank String aliasName, @RequestParam("file") @ValidImageFile MultipartFile file) {
        String photoUrl = personService.uploadPhoto(aliasName, file);
        return ResponseEntity.ok(photoUrl);
    }

}
