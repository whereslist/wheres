package com.wheres.api.activity.infrastructure.rest;

import com.wheres.api.activity.application.dto.*;
import com.wheres.api.activity.application.usecase.*;
import com.wheres.api.activity.domain.entity.Activity;
import com.wheres.api.activity.domain.model.ParticipantStatus;
import com.wheres.api.activity.infrastructure.presenter.ActivityPresenter;
import com.wheres.api.upload.application.dto.FileInput;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
public class ActivityController {

    private final CreateActivityUseCase createActivityUseCase;
    private final GetActivityBySlugUseCase getActivityBySlugUseCase;
    private final GetActivitiesByOwnerUseCase getActivitiesByOwnerUseCase;
    private final GetMyActivitiesUseCase getMyActivitiesUseCase;
    private final GetMyActivityParticipationUseCase getMyActivityParticipationUseCase;
    private final UpdateActivityUseCase updateActivityUseCase;
    private final DeleteActivityUseCase deleteActivityUseCase;
    private final JoinActivityUseCase joinActivityUseCase;
    private final LeaveActivityUseCase leaveActivityUseCase;
    private final UploadActivityPhotoUseCase uploadActivityPhotoUseCase;
    private final ActivityPresenter presenter;

    public ActivityController(
            CreateActivityUseCase createActivityUseCase,
            GetActivityBySlugUseCase getActivityBySlugUseCase,
            GetActivitiesByOwnerUseCase getActivitiesByOwnerUseCase,
            GetMyActivitiesUseCase getMyActivitiesUseCase,
            GetMyActivityParticipationUseCase getMyActivityParticipationUseCase,
            UpdateActivityUseCase updateActivityUseCase,
            DeleteActivityUseCase deleteActivityUseCase,
            JoinActivityUseCase joinActivityUseCase,
            LeaveActivityUseCase leaveActivityUseCase,
            UploadActivityPhotoUseCase uploadActivityPhotoUseCase,
            ActivityPresenter presenter) {
        this.createActivityUseCase = createActivityUseCase;
        this.getActivityBySlugUseCase = getActivityBySlugUseCase;
        this.getActivitiesByOwnerUseCase = getActivitiesByOwnerUseCase;
        this.getMyActivitiesUseCase = getMyActivitiesUseCase;
        this.getMyActivityParticipationUseCase = getMyActivityParticipationUseCase;
        this.updateActivityUseCase = updateActivityUseCase;
        this.deleteActivityUseCase = deleteActivityUseCase;
        this.joinActivityUseCase = joinActivityUseCase;
        this.leaveActivityUseCase = leaveActivityUseCase;
        this.uploadActivityPhotoUseCase = uploadActivityPhotoUseCase;
        this.presenter = presenter;
    }

    // ── Public ──────────────────────────────────────────────

    @GetMapping("/api/public/activities/{slug}")
    public ResponseEntity<ActivityResponseDTO> getBySlug(@PathVariable String slug) {
        Activity activity = getActivityBySlugUseCase.execute(slug);
        return ResponseEntity.ok(presenter.toResponseDTO(activity));
    }

    @GetMapping("/api/public/activities")
    public ResponseEntity<Page<ActivitySummaryDTO>> getByOwner(
            @RequestParam String ownerAlias,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(presenter.toSummaryPage(
                getActivitiesByOwnerUseCase.execute(ownerAlias, PageRequest.of(page, size))));
    }

    // ── Auth ────────────────────────────────────────────────

    @PostMapping("/api/auth/activities")
    public ResponseEntity<ActivityResponseDTO> create(@Valid @RequestBody CreateActivityRequestDTO dto) {
        Activity activity = createActivityUseCase.execute(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(presenter.toResponseDTO(activity));
    }

    @GetMapping("/api/auth/activities/mine")
    public ResponseEntity<Page<ActivitySummaryDTO>> getMyActivities(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(presenter.toSummaryPage(
                getMyActivitiesUseCase.execute(PageRequest.of(page, size))));
    }

    @PutMapping("/api/auth/activities/{slug}")
    public ResponseEntity<ActivityResponseDTO> update(
            @PathVariable String slug,
            @Valid @RequestBody UpdateActivityRequestDTO dto) {
        Activity activity = updateActivityUseCase.execute(slug, dto);
        return ResponseEntity.ok(presenter.toResponseDTO(activity));
    }

    @DeleteMapping("/api/auth/activities/{slug}")
    public ResponseEntity<Void> delete(@PathVariable String slug) {
        deleteActivityUseCase.execute(slug);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/api/auth/activities/{slug}/my-participation")
    public ResponseEntity<ParticipantStatus> getMyParticipation(@PathVariable String slug) {
        return getMyActivityParticipationUseCase.execute(slug)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.noContent().build());
    }

    @PostMapping("/api/auth/activities/{slug}/join")
    public ResponseEntity<Void> join(
            @PathVariable String slug,
            @RequestParam(required = false) ParticipantStatus status) {
        joinActivityUseCase.execute(slug, status);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/api/auth/activities/{slug}/leave")
    public ResponseEntity<Void> leave(@PathVariable String slug) {
        leaveActivityUseCase.execute(slug);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/api/auth/activities/{slug}/photos")
    public ResponseEntity<ActivityResponseDTO> uploadPhoto(
            @PathVariable String slug,
            @RequestParam("file") MultipartFile file) throws IOException {
        FileInput fileInput = new FileInput(
                file.getInputStream(),
                file.getOriginalFilename(),
                file.getContentType());
        Activity activity = uploadActivityPhotoUseCase.execute(slug, fileInput);
        return ResponseEntity.ok(presenter.toResponseDTO(activity));
    }
}
