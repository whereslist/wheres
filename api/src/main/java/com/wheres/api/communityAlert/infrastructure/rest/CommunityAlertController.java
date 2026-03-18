package com.wheres.api.communityAlert.infrastructure.rest;

import com.wheres.api.account.domain.gateway.AccountGateway;
import com.wheres.api.communityAlert.application.dto.CommunityAlertResponseDTO;
import com.wheres.api.communityAlert.application.dto.CreateCommunityAlertRequestDTO;
import com.wheres.api.communityAlert.application.dto.UpdateCommunityAlertRequestDTO;
import com.wheres.api.communityAlert.application.usecase.*;
import com.wheres.api.communityAlert.domain.model.VoteType;
import com.wheres.api.communityAlert.infrastructure.persistence.SpringDataCommunityAlertVoteRepository;
import com.wheres.api.communityAlert.infrastructure.presenter.CommunityAlertPresenter;
import com.wheres.api.upload.application.dto.FileInput;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@Validated
public class CommunityAlertController {

    private final CreateCommunityAlertUseCase createUseCase;
    private final UpdateCommunityAlertUseCase updateUseCase;
    private final UploadCommunityAlertPhotoUseCase uploadPhotoUseCase;
    private final GetNearbyCommunityAlertsUseCase getNearbyUseCase;
    private final GetCommunityAlertBySlugUseCase getBySlugUseCase;
    private final GetMyCommunityAlertsUseCase getMineUseCase;
    private final VoteCommunityAlertUseCase voteUseCase;
    private final DeleteCommunityAlertUseCase deleteUseCase;
    private final AccountGateway accountGateway;
    private final SpringDataCommunityAlertVoteRepository voteRepository;
    private final CommunityAlertPresenter presenter;

    public CommunityAlertController(CreateCommunityAlertUseCase createUseCase,
                                    UpdateCommunityAlertUseCase updateUseCase,
                                    UploadCommunityAlertPhotoUseCase uploadPhotoUseCase,
                                    GetNearbyCommunityAlertsUseCase getNearbyUseCase,
                                    GetCommunityAlertBySlugUseCase getBySlugUseCase,
                                    GetMyCommunityAlertsUseCase getMineUseCase,
                                    VoteCommunityAlertUseCase voteUseCase,
                                    DeleteCommunityAlertUseCase deleteUseCase,
                                    AccountGateway accountGateway,
                                    SpringDataCommunityAlertVoteRepository voteRepository,
                                    CommunityAlertPresenter presenter) {
        this.createUseCase = createUseCase;
        this.updateUseCase = updateUseCase;
        this.uploadPhotoUseCase = uploadPhotoUseCase;
        this.getNearbyUseCase = getNearbyUseCase;
        this.getBySlugUseCase = getBySlugUseCase;
        this.getMineUseCase = getMineUseCase;
        this.voteUseCase = voteUseCase;
        this.deleteUseCase = deleteUseCase;
        this.accountGateway = accountGateway;
        this.voteRepository = voteRepository;
        this.presenter = presenter;
    }

    @PostMapping("/api/auth/alerts")
    public ResponseEntity<CommunityAlertResponseDTO> create(
            @RequestBody @Valid CreateCommunityAlertRequestDTO dto) {
        var alert = createUseCase.execute(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(presenter.toResponseDTO(alert));
    }

    @GetMapping("/api/public/alerts/nearby")
    public ResponseEntity<List<CommunityAlertResponseDTO>> nearby(
            @RequestParam @NotNull @DecimalMin("-90.0") @DecimalMax("90.0") BigDecimal lat,
            @RequestParam @NotNull @DecimalMin("-180.0") @DecimalMax("180.0") BigDecimal lon,
            @RequestParam(required = false) Double radiusKm) {
        var alerts = presenter.toResponseDTOs(getNearbyUseCase.execute(lat, lon, radiusKm));
        return ResponseEntity.ok(alerts);
    }

    @GetMapping("/api/auth/alerts/mine")
    public ResponseEntity<List<CommunityAlertResponseDTO>> getMine() {
        var alerts = getMineUseCase.execute().stream()
                .map(a -> presenter.toResponseDTO(a, null, true))
                .toList();
        return ResponseEntity.ok(alerts);
    }

    @GetMapping("/api/public/alerts/{slug}")
    public ResponseEntity<CommunityAlertResponseDTO> getBySlug(@PathVariable String slug) {
        var alert = getBySlugUseCase.execute(slug);
        var sessionAccount = accountGateway.getSessionAccount();
        String userVote = sessionAccount
                .flatMap(acc -> voteRepository.findByAlertIdAndVoterAccountId(alert.getId(), acc.getId()))
                .map(vote -> vote.getVoteType().name())
                .orElse(null);
        boolean isOwner = sessionAccount
                .map(acc -> alert.getCreatorAccountId().equals(acc.getId()))
                .orElse(false);
        return ResponseEntity.ok(presenter.toResponseDTO(alert, userVote, isOwner));
    }

    @PostMapping("/api/auth/alerts/{slug}/vote")
    public ResponseEntity<Void> vote(
            @PathVariable String slug,
            @RequestParam @NotNull VoteType voteType) {
        voteUseCase.execute(slug, voteType);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/api/auth/alerts/{slug}")
    public ResponseEntity<CommunityAlertResponseDTO> update(
            @PathVariable String slug,
            @RequestBody @Valid UpdateCommunityAlertRequestDTO dto) {
        var alert = updateUseCase.execute(slug, dto);
        return ResponseEntity.ok(presenter.toResponseDTO(alert));
    }

    @PostMapping("/api/auth/alerts/{slug}/photo")
    public ResponseEntity<Map<String, String>> uploadPhoto(
            @PathVariable String slug,
            @RequestParam("file") MultipartFile file) throws IOException {
        var alert = uploadPhotoUseCase.execute(slug,
                new FileInput(file.getInputStream(), file.getOriginalFilename(), file.getContentType()));
        String secureUrl = presenter.secureUrl(alert.getPhotoUrl());
        return ResponseEntity.ok(Map.of("photoUrl", secureUrl != null ? secureUrl : ""));
    }

    @DeleteMapping("/api/auth/alerts/{slug}")
    public ResponseEntity<Void> delete(@PathVariable String slug) {
        deleteUseCase.execute(slug);
        return ResponseEntity.noContent().build();
    }
}
