package com.wheres.api.profileLinkPage.infrastructure.rest;

import com.wheres.api.profileLinkPage.application.dto.ProfileLinkPageResponseDTO;
import com.wheres.api.profileLinkPage.application.dto.UpsertProfileLinkPageRequestDTO;
import com.wheres.api.profileLinkPage.application.usecase.GetEditableProfileLinkPageUseCase;
import com.wheres.api.profileLinkPage.application.usecase.GetPublicProfileLinkPageUseCase;
import com.wheres.api.profileLinkPage.application.usecase.UpsertProfileLinkPageUseCase;
import com.wheres.api.profileLinkPage.infrastructure.presenter.ProfileLinkPagePresenter;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class ProfileLinkPageController {

    private final GetPublicProfileLinkPageUseCase getPublicProfileLinkPageUseCase;
    private final GetEditableProfileLinkPageUseCase getEditableProfileLinkPageUseCase;
    private final UpsertProfileLinkPageUseCase upsertProfileLinkPageUseCase;
    private final ProfileLinkPagePresenter profileLinkPagePresenter;

    public ProfileLinkPageController(GetPublicProfileLinkPageUseCase getPublicProfileLinkPageUseCase,
                                     GetEditableProfileLinkPageUseCase getEditableProfileLinkPageUseCase,
                                     UpsertProfileLinkPageUseCase upsertProfileLinkPageUseCase,
                                     ProfileLinkPagePresenter profileLinkPagePresenter) {
        this.getPublicProfileLinkPageUseCase = getPublicProfileLinkPageUseCase;
        this.getEditableProfileLinkPageUseCase = getEditableProfileLinkPageUseCase;
        this.upsertProfileLinkPageUseCase = upsertProfileLinkPageUseCase;
        this.profileLinkPagePresenter = profileLinkPagePresenter;
    }

    @GetMapping("/public/profiles/{aliasName}/me")
    public ResponseEntity<ProfileLinkPageResponseDTO> getPublic(@PathVariable String aliasName) {
        var page = getPublicProfileLinkPageUseCase.execute(aliasName);
        return ResponseEntity.ok(profileLinkPagePresenter.toPublicResponseDTO(page));
    }

    @GetMapping("/auth/profiles/{aliasName}/link-page")
    public ResponseEntity<ProfileLinkPageResponseDTO> getEditable(@PathVariable String aliasName) {
        var page = getEditableProfileLinkPageUseCase.execute(aliasName);
        return ResponseEntity.ok(profileLinkPagePresenter.toEditableResponseDTO(page));
    }

    @PatchMapping("/auth/profiles/{aliasName}/link-page")
    public ResponseEntity<ProfileLinkPageResponseDTO> upsert(@PathVariable String aliasName,
                                                              @RequestBody @Valid UpsertProfileLinkPageRequestDTO dto) {
        var page = upsertProfileLinkPageUseCase.execute(aliasName, dto);
        return ResponseEntity.ok(profileLinkPagePresenter.toEditableResponseDTO(page));
    }
}
