package com.wheres.api.announcement.infrastructure.rest;

import com.wheres.api.announcement.application.dto.*;
import com.wheres.api.announcement.application.usecase.*;
import com.wheres.api.announcement.infrastructure.presenter.AnnouncementPresenter;
import com.wheres.api.upload.application.dto.FileInput;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/api")
public class AnnouncementController {

    private final CreateAnnouncementUseCase createAnnouncementUseCase;
    private final GetAnnouncementBySlugUseCase getAnnouncementBySlugUseCase;
    private final GetAnnouncementsByOwnerUseCase getAnnouncementsByOwnerUseCase;
    private final SearchAnnouncementsUseCase searchAnnouncementsUseCase;
    private final GetMyAnnouncementsUseCase getMyAnnouncementsUseCase;
    private final UpdateAnnouncementUseCase updateAnnouncementUseCase;
    private final DeleteAnnouncementUseCase deleteAnnouncementUseCase;
    private final ChangeAnnouncementStatusUseCase changeAnnouncementStatusUseCase;
    private final UploadAnnouncementPhotoUseCase uploadAnnouncementPhotoUseCase;
    private final ReorderAnnouncementPhotosUseCase reorderAnnouncementPhotosUseCase;
    private final RemoveAnnouncementPhotoUseCase removeAnnouncementPhotoUseCase;
    private final IncrementAnnouncementViewUseCase incrementAnnouncementViewUseCase;
    private final AnnouncementPresenter announcementPresenter;

    public AnnouncementController(
            CreateAnnouncementUseCase createAnnouncementUseCase,
            GetAnnouncementBySlugUseCase getAnnouncementBySlugUseCase,
            GetAnnouncementsByOwnerUseCase getAnnouncementsByOwnerUseCase,
            SearchAnnouncementsUseCase searchAnnouncementsUseCase,
            GetMyAnnouncementsUseCase getMyAnnouncementsUseCase,
            UpdateAnnouncementUseCase updateAnnouncementUseCase,
            DeleteAnnouncementUseCase deleteAnnouncementUseCase,
            ChangeAnnouncementStatusUseCase changeAnnouncementStatusUseCase,
            UploadAnnouncementPhotoUseCase uploadAnnouncementPhotoUseCase,
            ReorderAnnouncementPhotosUseCase reorderAnnouncementPhotosUseCase,
            RemoveAnnouncementPhotoUseCase removeAnnouncementPhotoUseCase,
            IncrementAnnouncementViewUseCase incrementAnnouncementViewUseCase,
            AnnouncementPresenter announcementPresenter) {
        this.createAnnouncementUseCase = createAnnouncementUseCase;
        this.getAnnouncementBySlugUseCase = getAnnouncementBySlugUseCase;
        this.getAnnouncementsByOwnerUseCase = getAnnouncementsByOwnerUseCase;
        this.searchAnnouncementsUseCase = searchAnnouncementsUseCase;
        this.getMyAnnouncementsUseCase = getMyAnnouncementsUseCase;
        this.updateAnnouncementUseCase = updateAnnouncementUseCase;
        this.deleteAnnouncementUseCase = deleteAnnouncementUseCase;
        this.changeAnnouncementStatusUseCase = changeAnnouncementStatusUseCase;
        this.uploadAnnouncementPhotoUseCase = uploadAnnouncementPhotoUseCase;
        this.reorderAnnouncementPhotosUseCase = reorderAnnouncementPhotosUseCase;
        this.removeAnnouncementPhotoUseCase = removeAnnouncementPhotoUseCase;
        this.incrementAnnouncementViewUseCase = incrementAnnouncementViewUseCase;
        this.announcementPresenter = announcementPresenter;
    }

    @GetMapping("/public/announcements/{slug}")
    public ResponseEntity<AnnouncementResponseDTO> getBySlug(@PathVariable String slug) {
        var announcement = getAnnouncementBySlugUseCase.execute(slug);
        return ResponseEntity.ok(announcementPresenter.toResponseDTO(announcement));
    }

    @PostMapping("/public/announcements/{slug}/view")
    public ResponseEntity<Void> incrementView(@PathVariable String slug) {
        incrementAnnouncementViewUseCase.execute(slug);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/public/announcements")
    public ResponseEntity<Page<AnnouncementResponseDTO>> getAnnouncements(
            @RequestParam(required = false) String ownerAlias,
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        if (ownerAlias != null && !ownerAlias.isBlank()) {
            var announcements = getAnnouncementsByOwnerUseCase.execute(ownerAlias, page, size);
            return ResponseEntity.ok(announcementPresenter.toResponsePage(announcements));
        }
        var announcements = searchAnnouncementsUseCase.execute(q, page, size);
        return ResponseEntity.ok(announcementPresenter.toResponsePage(announcements));
    }

    @GetMapping("/auth/announcements/mine")
    public ResponseEntity<Page<AnnouncementResponseDTO>> getMyAnnouncements(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        var announcements = getMyAnnouncementsUseCase.execute(page, size);
        return ResponseEntity.ok(announcementPresenter.toResponsePage(announcements));
    }

    @PostMapping("/auth/announcements")
    public ResponseEntity<AnnouncementResponseDTO> create(@RequestBody @Valid CreateAnnouncementRequestDTO dto) {
        var announcement = createAnnouncementUseCase.execute(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(announcementPresenter.toResponseDTO(announcement));
    }

    @PutMapping("/auth/announcements/{slug}")
    public ResponseEntity<AnnouncementResponseDTO> update(
            @PathVariable String slug,
            @RequestBody UpdateAnnouncementRequestDTO dto) {
        var announcement = updateAnnouncementUseCase.execute(slug, dto);
        return ResponseEntity.ok(announcementPresenter.toResponseDTO(announcement));
    }

    @PostMapping("/auth/announcements/{slug}/photos")
    public ResponseEntity<AnnouncementResponseDTO> uploadPhoto(
            @PathVariable String slug,
            @RequestParam("file") MultipartFile file) throws IOException {
        FileInput fileInput = new FileInput(file.getInputStream(), file.getOriginalFilename(), file.getContentType());
        var announcement = uploadAnnouncementPhotoUseCase.execute(slug, fileInput);
        return ResponseEntity.ok(announcementPresenter.toResponseDTO(announcement));
    }

    @PatchMapping("/auth/announcements/{slug}/photos/reorder")
    public ResponseEntity<AnnouncementResponseDTO> reorderPhotos(
            @PathVariable String slug,
            @RequestBody ReorderAnnouncementPhotosRequestDTO dto) {
        var announcement = reorderAnnouncementPhotosUseCase.execute(slug, dto.order());
        return ResponseEntity.ok(announcementPresenter.toResponseDTO(announcement));
    }

    @DeleteMapping("/auth/announcements/{slug}/photos/{index}")
    public ResponseEntity<AnnouncementResponseDTO> removePhoto(
            @PathVariable String slug,
            @PathVariable int index) {
        var announcement = removeAnnouncementPhotoUseCase.execute(slug, index);
        return ResponseEntity.ok(announcementPresenter.toResponseDTO(announcement));
    }

    @DeleteMapping("/auth/announcements/{slug}")
    public ResponseEntity<Void> delete(@PathVariable String slug) {
        deleteAnnouncementUseCase.execute(slug);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/auth/announcements/{slug}/status")
    public ResponseEntity<AnnouncementResponseDTO> changeStatus(
            @PathVariable String slug,
            @RequestBody @Valid ChangeAnnouncementStatusRequestDTO dto) {
        var announcement = changeAnnouncementStatusUseCase.execute(slug, dto);
        return ResponseEntity.ok(announcementPresenter.toResponseDTO(announcement));
    }
}
