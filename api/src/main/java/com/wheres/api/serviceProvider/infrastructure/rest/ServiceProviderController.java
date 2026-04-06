package com.wheres.api.serviceProvider.infrastructure.rest;

import com.wheres.api.serviceProvider.application.dto.CreateServiceProviderRequestDTO;
import com.wheres.api.serviceProvider.application.dto.ReorderServiceProviderGalleryRequestDTO;
import com.wheres.api.serviceProvider.application.dto.ServiceProviderResponseDTO;
import com.wheres.api.serviceProvider.application.dto.UpdateServiceProviderRequestDTO;
import com.wheres.api.serviceProvider.application.usecase.*;
import com.wheres.api.review.application.dto.NewReviewRequestDTO;
import com.wheres.api.review.application.dto.ReviewDTO;
import com.wheres.api.review.application.dto.ReviewListingFilter;
import com.wheres.api.review.infrastructure.presenter.ReviewPresenter;
import com.wheres.api.shared.enumerator.PriceRange;
import com.wheres.api.upload.application.dto.FileInput;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/api")
public class ServiceProviderController {

    private final CreateServiceProviderUseCase createUseCase;
    private final UpdateServiceProviderUseCase updateUseCase;
    private final GetServiceProviderUseCase getUseCase;
    private final GetMyServiceProviderUseCase getMyUseCase;
    private final DeleteServiceProviderUseCase deleteUseCase;
    private final UploadServiceProviderProfilePhotoUseCase uploadProfilePhotoUseCase;
    private final UploadServiceProviderGalleryPhotoUseCase uploadGalleryPhotoUseCase;
    private final ReorderServiceProviderGalleryUseCase reorderGalleryUseCase;
    private final RemoveServiceProviderGalleryPhotoUseCase removeGalleryPhotoUseCase;
    private final SaveServiceProviderReviewUseCase saveReviewUseCase;
    private final DeleteServiceProviderReviewUseCase deleteReviewUseCase;
    private final GetMyReviewForServiceProviderUseCase getMyReviewUseCase;
    private final GetServiceProviderReviewsUseCase getReviewsUseCase;
    private final ReviewPresenter reviewPresenter;

    public ServiceProviderController(
            CreateServiceProviderUseCase createUseCase,
            UpdateServiceProviderUseCase updateUseCase,
            GetServiceProviderUseCase getUseCase,
            GetMyServiceProviderUseCase getMyUseCase,
            DeleteServiceProviderUseCase deleteUseCase,
            UploadServiceProviderProfilePhotoUseCase uploadProfilePhotoUseCase,
            UploadServiceProviderGalleryPhotoUseCase uploadGalleryPhotoUseCase,
            ReorderServiceProviderGalleryUseCase reorderGalleryUseCase,
            RemoveServiceProviderGalleryPhotoUseCase removeGalleryPhotoUseCase,
            SaveServiceProviderReviewUseCase saveReviewUseCase,
            DeleteServiceProviderReviewUseCase deleteReviewUseCase,
            GetMyReviewForServiceProviderUseCase getMyReviewUseCase,
            GetServiceProviderReviewsUseCase getReviewsUseCase,
            ReviewPresenter reviewPresenter) {
        this.createUseCase = createUseCase;
        this.updateUseCase = updateUseCase;
        this.getUseCase = getUseCase;
        this.getMyUseCase = getMyUseCase;
        this.deleteUseCase = deleteUseCase;
        this.uploadProfilePhotoUseCase = uploadProfilePhotoUseCase;
        this.uploadGalleryPhotoUseCase = uploadGalleryPhotoUseCase;
        this.reorderGalleryUseCase = reorderGalleryUseCase;
        this.removeGalleryPhotoUseCase = removeGalleryPhotoUseCase;
        this.saveReviewUseCase = saveReviewUseCase;
        this.deleteReviewUseCase = deleteReviewUseCase;
        this.getMyReviewUseCase = getMyReviewUseCase;
        this.getReviewsUseCase = getReviewsUseCase;
        this.reviewPresenter = reviewPresenter;
    }

    @PostMapping("/service-providers")
    public ResponseEntity<ServiceProviderResponseDTO> create(
            @Valid @RequestBody CreateServiceProviderRequestDTO dto) {
        var profile = createUseCase.execute(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(getUseCase.execute(profile.getAliasName()));
    }

    @PatchMapping("/service-providers/{aliasName}")
    public ResponseEntity<ServiceProviderResponseDTO> update(
            @PathVariable String aliasName,
            @Valid @RequestBody UpdateServiceProviderRequestDTO dto) {
        updateUseCase.execute(aliasName, dto);
        return ResponseEntity.ok(getUseCase.execute(aliasName));
    }

    @GetMapping("/public/service-providers/{aliasName}")
    public ResponseEntity<ServiceProviderResponseDTO> getPublic(@PathVariable String aliasName) {
        return ResponseEntity.ok(getUseCase.execute(aliasName));
    }

    @GetMapping("/service-providers/me")
    public ResponseEntity<ServiceProviderResponseDTO> getMy() {
        return getMyUseCase.execute()
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.noContent().build());
    }

    @DeleteMapping("/service-providers/{aliasName}")
    public ResponseEntity<Void> delete(@PathVariable String aliasName) {
        deleteUseCase.execute(aliasName);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/service-providers/{aliasName}/photo")
    public ResponseEntity<ServiceProviderResponseDTO> uploadProfilePhoto(
            @PathVariable String aliasName,
            @RequestParam("file") MultipartFile file) throws IOException {
        FileInput fileInput = new FileInput(file.getInputStream(), file.getOriginalFilename(), file.getContentType());
        uploadProfilePhotoUseCase.execute(aliasName, fileInput);
        return ResponseEntity.ok(getUseCase.execute(aliasName));
    }

    @PostMapping("/service-providers/{aliasName}/gallery")
    public ResponseEntity<ServiceProviderResponseDTO> uploadGalleryPhoto(
            @PathVariable String aliasName,
            @RequestParam("file") MultipartFile file) throws IOException {
        FileInput fileInput = new FileInput(file.getInputStream(), file.getOriginalFilename(), file.getContentType());
        uploadGalleryPhotoUseCase.execute(aliasName, fileInput);
        return ResponseEntity.ok(getUseCase.execute(aliasName));
    }

    @PatchMapping("/service-providers/{aliasName}/gallery/reorder")
    public ResponseEntity<ServiceProviderResponseDTO> reorderGallery(
            @PathVariable String aliasName,
            @RequestBody ReorderServiceProviderGalleryRequestDTO dto) {
        reorderGalleryUseCase.execute(aliasName, dto.order());
        return ResponseEntity.ok(getUseCase.execute(aliasName));
    }

    @DeleteMapping("/service-providers/{aliasName}/gallery/{index}")
    public ResponseEntity<ServiceProviderResponseDTO> removeGalleryPhoto(
            @PathVariable String aliasName,
            @PathVariable int index) {
        removeGalleryPhotoUseCase.execute(aliasName, index);
        return ResponseEntity.ok(getUseCase.execute(aliasName));
    }

    @GetMapping("/public/service-providers/{aliasName}/reviews")
    public ResponseEntity<Page<ReviewDTO>> getReviews(
            @PathVariable String aliasName,
            @RequestParam(required = false) Integer rating,
            @RequestParam(name = "priceRange", required = false) PriceRange priceRange,
            @RequestParam(name = "q", required = false) String q,
            @RequestParam(name = "dateFrom", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
            @RequestParam(name = "dateTo", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo,
            Pageable pageable) {
        var filter = new ReviewListingFilter();
        filter.setQ(q);
        filter.setRating(rating);
        filter.setPriceRange(priceRange);
        filter.setDateFrom(dateFrom);
        filter.setDateTo(dateTo);
        var reviews = getReviewsUseCase.execute(aliasName, rating, pageable, filter);
        return ResponseEntity.ok(reviews.map(reviewPresenter::toReviewDTO));
    }

    @PostMapping("/auth/service-providers/{aliasName}/review")
    public ResponseEntity<Void> addReview(
            @PathVariable String aliasName,
            @RequestBody @Valid NewReviewRequestDTO dto) {
        saveReviewUseCase.execute(aliasName, dto.rating(), dto.recommends(), dto.commentary());
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/auth/service-providers/{aliasName}/review")
    public ResponseEntity<Void> deleteReview(@PathVariable String aliasName) {
        deleteReviewUseCase.execute(aliasName);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/auth/service-providers/{aliasName}/review/me")
    public ResponseEntity<ReviewDTO> getMyReview(@PathVariable String aliasName) {
        var review = getMyReviewUseCase.execute(aliasName);
        if (review == null) return ResponseEntity.noContent().build();
        return ResponseEntity.ok(reviewPresenter.toReviewDTO(review));
    }
}
