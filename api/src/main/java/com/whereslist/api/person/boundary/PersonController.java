package com.whereslist.api.person.boundary;

import com.whereslist.api.alias.boundary.AliasNameRequestDTO;
import com.whereslist.api.shared.validation.annotation.ValidImageFile;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.NonNull;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api")
public class PersonController {

    private final PersonService personService;

    public PersonController(PersonService personService) {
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
    public ResponseEntity<Void> patchPublicName(@RequestBody @Valid String publicName) {
        personService.updatePublicName(publicName);
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/auth/persons/patch-description")
    public ResponseEntity<Void> patchDescription(@RequestBody @Valid String description) {
        personService.updateDescription(description);
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/auth/persons/patch-alias")
    public ResponseEntity<Void> patchAliasName(@RequestBody @Valid AliasNameRequestDTO aliasNameRequestDTO) {
        personService.updateAlias(aliasNameRequestDTO);
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/protected/persons/{personId}/upload-photo")
    public ResponseEntity<String> uploadPhoto(@PathVariable @NotNull @Positive @NonNull Long personId, @RequestParam("file") @ValidImageFile MultipartFile file) {
        String photoUrl = personService.uploadPhoto(personId, file);
        return ResponseEntity.ok(photoUrl);
    }

}
