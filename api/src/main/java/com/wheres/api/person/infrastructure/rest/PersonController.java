package com.wheres.api.person.infrastructure.rest;

import com.wheres.api.account.application.usecase.GetCurrentAccountUseCase;
import com.wheres.api.person.application.dto.PersonProfileResponseDTO;
import com.wheres.api.person.application.dto.PersonResponseDTO;
import com.wheres.api.person.application.dto.UpdatePersonDetailsRequestDTO;
import com.wheres.api.person.application.usecase.DeletePersonPhotoUseCase;
import com.wheres.api.person.application.usecase.FindPersonByAliasUseCase;
import com.wheres.api.person.application.usecase.UpdatePersonDetailsUseCase;
import com.wheres.api.person.application.usecase.UploadPersonPhotoUseCase;
import com.wheres.api.person.infrastructure.presenter.PersonPresenter;
import com.wheres.api.shared.validation.annotation.ValidImageFile;
import com.wheres.api.upload.application.dto.FileInput;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/api")
public class PersonController {

    private final GetCurrentAccountUseCase getCurrentAccountUseCase;
    private final FindPersonByAliasUseCase findPersonByAliasUseCase;
    private final UpdatePersonDetailsUseCase updatePersonDetailsUseCase;
    private final UploadPersonPhotoUseCase uploadPersonPhotoUseCase;
    private final DeletePersonPhotoUseCase deletePersonPhotoUseCase;
    private final PersonPresenter personPresenter;

    public PersonController(
            GetCurrentAccountUseCase getCurrentAccountUseCase,
            FindPersonByAliasUseCase findPersonByAliasUseCase,
            UpdatePersonDetailsUseCase updatePersonDetailsUseCase,
            UploadPersonPhotoUseCase uploadPersonPhotoUseCase,
            DeletePersonPhotoUseCase deletePersonPhotoUseCase,
            PersonPresenter personPresenter) {
        this.getCurrentAccountUseCase = getCurrentAccountUseCase;
        this.findPersonByAliasUseCase = findPersonByAliasUseCase;
        this.updatePersonDetailsUseCase = updatePersonDetailsUseCase;
        this.uploadPersonPhotoUseCase = uploadPersonPhotoUseCase;
        this.deletePersonPhotoUseCase = deletePersonPhotoUseCase;
        this.personPresenter = personPresenter;
    }

    @GetMapping("/public/persons/by-alias/{aliasName}")
    public ResponseEntity<PersonProfileResponseDTO> findByAliasName(@PathVariable String aliasName) {
        var result = findPersonByAliasUseCase.execute(aliasName);
        var dto = personPresenter.toPersonProfileResponseDTO(result.person(), result.isFollowing(), result.isFavorite());
        return ResponseEntity.ok(dto);
    }

    @GetMapping("/auth/persons/me")
    public ResponseEntity<PersonProfileResponseDTO> getCurrentPerson() {
        var account = getCurrentAccountUseCase.execute();
        var person = account.getPerson();
        var dto = personPresenter.toPersonProfileResponseDTO(person, false, false);
        return ResponseEntity.ok(dto);
    }

    @PatchMapping("/auth/persons/me/details")
    public ResponseEntity<Void> patchAccountDetails(@RequestBody @Valid UpdatePersonDetailsRequestDTO dto) {
        updatePersonDetailsUseCase.execute(dto);
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/auth/persons/me/photo")
    public ResponseEntity<PersonResponseDTO> uploadPhoto(@RequestParam("file") @ValidImageFile MultipartFile file) throws IOException {
        FileInput fileInput = new FileInput(
                file.getInputStream(),
                file.getOriginalFilename(),
                file.getContentType()
        );
        var updatedPerson = uploadPersonPhotoUseCase.execute(fileInput);
        var dto = personPresenter.toPersonResponseDTO(updatedPerson);
        return ResponseEntity.ok(dto);
    }

    @DeleteMapping("/auth/persons/me/photo")
    public ResponseEntity<Void> deletePhoto() {
        deletePersonPhotoUseCase.execute();
        return ResponseEntity.noContent().build();
    }
}