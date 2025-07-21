package com.wheres.api.person.infrastructure.rest;

import com.wheres.api.account.application.usecase.GetCurrentAccountUseCase;
import com.wheres.api.alias.application.dto.AliasNameRequestDTO;
import com.wheres.api.person.application.dto.PersonProfileResponseDTO;
import com.wheres.api.person.application.dto.PersonResponseDTO;
import com.wheres.api.person.application.usecase.*;
import com.wheres.api.person.infrastructure.presenter.PersonPresenter;
import com.wheres.api.shared.application.dto.DescriptionRequestDTO;
import com.wheres.api.shared.application.dto.NameRequestDTO;
import com.wheres.api.shared.validation.annotation.ValidImageFile;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api")
public class PersonController {
    private final GetCurrentAccountUseCase getCurrentAccountUseCase;
    private final FindPersonByAliasUseCase findPersonByAliasUseCase;
    private final UpdatePersonNameUseCase updatePersonNameUseCase;
    private final UpdatePersonDescriptionUseCase updatePersonDescriptionUseCase;
    private final UpdatePersonAliasUseCase updatePersonAliasUseCase;
    private final UploadPersonPhotoUseCase uploadPersonPhotoUseCase;
    private final PersonPresenter personPresenter;

    public PersonController(
            GetCurrentAccountUseCase getCurrentAccountUseCase,
            FindPersonByAliasUseCase findPersonByAliasUseCase,
            UpdatePersonNameUseCase updatePersonNameUseCase,
            UpdatePersonDescriptionUseCase updatePersonDescriptionUseCase,
            UpdatePersonAliasUseCase updatePersonAliasUseCase,
            UploadPersonPhotoUseCase uploadPersonPhotoUseCase,
            PersonPresenter personPresenter) {
        this.getCurrentAccountUseCase = getCurrentAccountUseCase;
        this.findPersonByAliasUseCase = findPersonByAliasUseCase;
        this.updatePersonNameUseCase = updatePersonNameUseCase;
        this.updatePersonDescriptionUseCase = updatePersonDescriptionUseCase;
        this.updatePersonAliasUseCase = updatePersonAliasUseCase;
        this.uploadPersonPhotoUseCase = uploadPersonPhotoUseCase;
        this.personPresenter = personPresenter;
    }

    @GetMapping("/public/persons/by-alias/{aliasName}")
    public ResponseEntity<PersonProfileResponseDTO> findByAliasName(@PathVariable String aliasName) {
        var personDomain = findPersonByAliasUseCase.execute(aliasName);
        var dto = personPresenter.toPersonProfileResponseDTO(personDomain);
        return ResponseEntity.ok(dto);
    }

    @GetMapping("/auth/persons/current")
    public ResponseEntity<PersonResponseDTO> getCurrentPerson() {
        var account = getCurrentAccountUseCase.execute();
        var person = account.getPerson();
        var dto = personPresenter.toPersonResponseDTO(person);
        return ResponseEntity.ok(dto);
    }

    @PatchMapping("/auth/persons/patch-public-name")
    public ResponseEntity<Void> patchPublicName(@RequestBody @Valid NameRequestDTO nameRequestDTO) {
        updatePersonNameUseCase.execute(nameRequestDTO.name());
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/auth/persons/patch-description")
    public ResponseEntity<Void> patchDescription(@RequestBody DescriptionRequestDTO descriptionRequestDTO) {
        updatePersonDescriptionUseCase.execute(descriptionRequestDTO.description());
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/auth/persons/patch-alias")
    public ResponseEntity<Void> patchAliasName(@RequestBody @Valid AliasNameRequestDTO aliasNameRequestDTO) {
        updatePersonAliasUseCase.execute(aliasNameRequestDTO.aliasName());
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/protected/persons/upload-photo")
    public ResponseEntity<String> uploadPhoto(@RequestParam("file") @ValidImageFile MultipartFile file) {
        String photoUrl = uploadPersonPhotoUseCase.execute(file);
        return ResponseEntity.ok(photoUrl);
    }
}