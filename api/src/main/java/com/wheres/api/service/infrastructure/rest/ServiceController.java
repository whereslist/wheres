package com.wheres.api.service.infrastructure.rest;

import com.wheres.api.review.application.dto.NewReviewRequestDTO;
import com.wheres.api.review.application.dto.ReviewDTO;
import com.wheres.api.review.application.dto.ReviewListingFilter;
import com.wheres.api.review.infrastructure.presenter.ReviewPresenter;
import com.wheres.api.shared.enumerator.PriceRange;
import com.wheres.api.service.application.dto.ServiceListingFilter;
import com.wheres.api.service.application.dto.*;
import com.wheres.api.service.application.usecase.*;
import com.wheres.api.service.infrastructure.presenter.ServicePresenter;
import com.wheres.api.upload.application.dto.FileInput;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;

import java.io.IOException;

@RestController
@RequestMapping("/api")
public class ServiceController {

    private final CreateServiceUseCase createServiceUseCase;
    private final GetServiceBySlugUseCase getServiceBySlugUseCase;
    private final GetServicesByOwnerUseCase getServicesByOwnerUseCase;
    private final SearchServicesUseCase searchServicesUseCase;
    private final GetMyServicesUseCase getMyServicesUseCase;
    private final UpdateServiceUseCase updateServiceUseCase;
    private final DeleteServiceUseCase deleteServiceUseCase;
    private final ChangeServiceStatusUseCase changeServiceStatusUseCase;
    private final UploadServicePhotoUseCase uploadServicePhotoUseCase;
    private final ReorderServicePhotosUseCase reorderServicePhotosUseCase;
    private final RemoveServicePhotoUseCase removeServicePhotoUseCase;
    private final SaveServiceReviewUseCase saveServiceReviewUseCase;
    private final DeleteServiceReviewUseCase deleteServiceReviewUseCase;
    private final GetMyReviewForServiceUseCase getMyReviewForServiceUseCase;
    private final GetServiceReviewsUseCase getServiceReviewsUseCase;
    private final ServicePresenter servicePresenter;
    private final ReviewPresenter reviewPresenter;

    public ServiceController(
            CreateServiceUseCase createServiceUseCase,
            GetServiceBySlugUseCase getServiceBySlugUseCase,
            GetServicesByOwnerUseCase getServicesByOwnerUseCase,
            SearchServicesUseCase searchServicesUseCase,
            GetMyServicesUseCase getMyServicesUseCase,
            UpdateServiceUseCase updateServiceUseCase,
            DeleteServiceUseCase deleteServiceUseCase,
            ChangeServiceStatusUseCase changeServiceStatusUseCase,
            UploadServicePhotoUseCase uploadServicePhotoUseCase,
            ReorderServicePhotosUseCase reorderServicePhotosUseCase,
            RemoveServicePhotoUseCase removeServicePhotoUseCase,
            SaveServiceReviewUseCase saveServiceReviewUseCase,
            DeleteServiceReviewUseCase deleteServiceReviewUseCase,
            GetMyReviewForServiceUseCase getMyReviewForServiceUseCase,
            GetServiceReviewsUseCase getServiceReviewsUseCase,
            ServicePresenter servicePresenter,
            ReviewPresenter reviewPresenter) {
        this.createServiceUseCase = createServiceUseCase;
        this.getServiceBySlugUseCase = getServiceBySlugUseCase;
        this.getServicesByOwnerUseCase = getServicesByOwnerUseCase;
        this.searchServicesUseCase = searchServicesUseCase;
        this.getMyServicesUseCase = getMyServicesUseCase;
        this.updateServiceUseCase = updateServiceUseCase;
        this.deleteServiceUseCase = deleteServiceUseCase;
        this.changeServiceStatusUseCase = changeServiceStatusUseCase;
        this.uploadServicePhotoUseCase = uploadServicePhotoUseCase;
        this.reorderServicePhotosUseCase = reorderServicePhotosUseCase;
        this.removeServicePhotoUseCase = removeServicePhotoUseCase;
        this.saveServiceReviewUseCase = saveServiceReviewUseCase;
        this.deleteServiceReviewUseCase = deleteServiceReviewUseCase;
        this.getMyReviewForServiceUseCase = getMyReviewForServiceUseCase;
        this.getServiceReviewsUseCase = getServiceReviewsUseCase;
        this.servicePresenter = servicePresenter;
        this.reviewPresenter = reviewPresenter;
    }

    @GetMapping("/public/services/{slug}")
    public ResponseEntity<ServiceResponseDTO> getBySlug(@PathVariable String slug) {
        var service = getServiceBySlugUseCase.execute(slug);
        return ResponseEntity.ok(servicePresenter.toResponseDTO(service));
    }

    @GetMapping("/public/services")
    public ResponseEntity<Page<ServiceSummaryDTO>> getServices(
            @RequestParam(required = false) String ownerAlias,
            @RequestParam(required = false) String q,
            @RequestParam(name = "categoryId", required = false) String categoryId,
            @RequestParam(name = "priceMin", required = false) java.math.BigDecimal priceMin,
            @RequestParam(name = "priceMax", required = false) java.math.BigDecimal priceMax,
            @RequestParam(name = "status", required = false) String status,
            @RequestParam(name = "sort", defaultValue = "newest") String sort,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        if (ownerAlias != null && !ownerAlias.isBlank()) {
            var filter = new ServiceListingFilter();
            filter.setQ(q);
            filter.setCategoryId(categoryId);
            filter.setPriceMin(priceMin);
            filter.setPriceMax(priceMax);
            filter.setStatus(status);
            filter.setSort(sort);

            var services = getServicesByOwnerUseCase.execute(ownerAlias, page, size, filter);
            return ResponseEntity.ok(servicePresenter.toSummaryPage(services));
        }
        var services = searchServicesUseCase.execute(q, page, size);
        return ResponseEntity.ok(servicePresenter.toSummaryPage(services));
    }

    @GetMapping("/auth/services/mine")
    public ResponseEntity<Page<ServiceResponseDTO>> getMyServices(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        var services = getMyServicesUseCase.execute(page, size);
        return ResponseEntity.ok(servicePresenter.toResponsePage(services));
    }

    @PostMapping("/auth/services")
    public ResponseEntity<ServiceResponseDTO> create(@RequestBody @Valid CreateServiceRequestDTO dto) {
        var service = createServiceUseCase.execute(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(servicePresenter.toResponseDTO(service));
    }

    @PutMapping("/auth/services/{slug}")
    public ResponseEntity<ServiceResponseDTO> update(
            @PathVariable String slug,
            @RequestBody UpdateServiceRequestDTO dto) {
        var service = updateServiceUseCase.execute(slug, dto);
        return ResponseEntity.ok(servicePresenter.toResponseDTO(service));
    }

    @PostMapping("/auth/services/{slug}/photos")
    public ResponseEntity<ServiceResponseDTO> uploadPhoto(
            @PathVariable String slug,
            @RequestParam("file") MultipartFile file) throws IOException {
        FileInput fileInput = new FileInput(file.getInputStream(), file.getOriginalFilename(), file.getContentType());
        var service = uploadServicePhotoUseCase.execute(slug, fileInput);
        return ResponseEntity.ok(servicePresenter.toResponseDTO(service));
    }

    @PatchMapping("/auth/services/{slug}/photos/reorder")
    public ResponseEntity<ServiceResponseDTO> reorderPhotos(
            @PathVariable String slug,
            @RequestBody ReorderServicePhotosRequestDTO dto) {
        var service = reorderServicePhotosUseCase.execute(slug, dto.order());
        return ResponseEntity.ok(servicePresenter.toResponseDTO(service));
    }

    @DeleteMapping("/auth/services/{slug}/photos/{index}")
    public ResponseEntity<ServiceResponseDTO> removePhoto(
            @PathVariable String slug,
            @PathVariable int index) {
        var service = removeServicePhotoUseCase.execute(slug, index);
        return ResponseEntity.ok(servicePresenter.toResponseDTO(service));
    }

    @DeleteMapping("/auth/services/{slug}")
    public ResponseEntity<Void> delete(@PathVariable String slug) {
        deleteServiceUseCase.execute(slug);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/auth/services/{slug}/status")
    public ResponseEntity<ServiceResponseDTO> changeStatus(
            @PathVariable String slug,
            @RequestBody @Valid ChangeServiceStatusRequestDTO dto) {
        var service = changeServiceStatusUseCase.execute(slug, dto);
        return ResponseEntity.ok(servicePresenter.toResponseDTO(service));
    }

    @PostMapping("/auth/services/{slug}/review")
    public ResponseEntity<Void> addReview(
            @PathVariable String slug,
            @RequestBody @Valid NewReviewRequestDTO dto) {
        saveServiceReviewUseCase.execute(slug, dto.rating(), dto.recommends(), dto.commentary(), dto.averageSpent(), dto.priceRange());
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @DeleteMapping("/auth/services/{slug}/review")
    public ResponseEntity<Void> deleteReview(@PathVariable String slug) {
        deleteServiceReviewUseCase.execute(slug);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/auth/services/{slug}/my-review")
    public ResponseEntity<ReviewDTO> getMyReview(@PathVariable String slug) {
        var review = getMyReviewForServiceUseCase.execute(slug);
        return ResponseEntity.ok(reviewPresenter.toReviewDTO(review));
    }

    @GetMapping("/public/services/{slug}/reviews")
    public ResponseEntity<Page<ReviewDTO>> getServiceReviews(
            @PathVariable String slug,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size,
            @RequestParam(name = "sort", defaultValue = "newest") String sort,
            @RequestParam(name = "rating", required = false) Integer rating,
            @RequestParam(name = "priceRange", required = false) PriceRange priceRange,
            @RequestParam(name = "q", required = false) String q,
            @RequestParam(name = "dateFrom", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
            @RequestParam(name = "dateTo", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo) {
        var pageable = buildReviewPageable(page, size, sort);
        var filter = new ReviewListingFilter();
        filter.setQ(q);
        filter.setRating(rating);
        filter.setPriceRange(priceRange);
        filter.setDateFrom(dateFrom);
        filter.setDateTo(dateTo);
        var reviewsPage = getServiceReviewsUseCase.execute(slug, rating, pageable, filter);
        var dtoPage = reviewsPage.map(reviewPresenter::toReviewDTO);
        return ResponseEntity.ok(dtoPage);
    }

    private PageRequest buildReviewPageable(int page, int size, String sort) {
        return switch (sort) {
            case "highest" -> PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "rating"));
            case "lowest" -> PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "rating"));
            default -> PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        };
    }
}
