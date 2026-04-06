package com.wheres.api.place.infrastructure.rest;

import com.wheres.api.address.application.dto.NewAddressDTO;
import com.wheres.api.openingHour.application.dto.OpeningHourDTO;
import com.wheres.api.place.application.dto.NewPlaceDTO;
import com.wheres.api.place.application.dto.PlaceProfileResponseDTO;
import com.wheres.api.place.application.dto.UpdatePlaceDetailsRequestDTO;
import com.wheres.api.place.application.usecase.*;
import com.wheres.api.place.infrastructure.presenter.PlacePresenter;
import com.wheres.api.review.application.dto.NewReviewRequestDTO;
import com.wheres.api.review.application.dto.ReviewDTO;
import com.wheres.api.review.application.dto.ReviewListingFilter;
import com.wheres.api.review.infrastructure.presenter.ReviewPresenter;
import com.wheres.api.shared.enumerator.PriceRange;
import com.wheres.api.shared.validation.annotation.ValidImageFile;
import com.wheres.api.upload.application.dto.FileInput;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
public class PlaceController {

    private final FindPlaceByAliasNameUseCase findPlaceByAliasNameUseCase;
    private final FindPlacesByOwnerUseCase findPlacesByOwnerUseCase;
    private final UploadPlacePhotoUseCase uploadPlacePhotoUseCase;
    private final CreatePlaceUseCase createPlaceUseCase;
    private final UpdatePlaceDetailsUseCase updatePlaceDetailsUseCase;
    private final UpdatePlaceOpeningHoursUseCase updatePlaceOpeningHoursUseCase;
    private final UpdatePlaceAddressUseCase updatePlaceAddressUseCase;
    private final SavePlaceReviewUseCase savePlaceReviewUseCase;
    private final GetMyReviewForPlaceUseCase getMyReviewForPlaceUseCase;
    private final DeletePlaceReviewUseCase deletePlaceReviewUseCase;
    private final DeletePlaceUseCase deletePlaceUseCase;
    private final GetPlaceReviewsUseCase getPlaceReviewsUseCase;
    private final PlacePresenter placePresenter;
    private final ReviewPresenter reviewPresenter;

    public PlaceController(FindPlaceByAliasNameUseCase findPlaceByAliasNameUseCase,
                           FindPlacesByOwnerUseCase findPlacesByOwnerUseCase,
                           UploadPlacePhotoUseCase uploadPlacePhotoUseCase,
                           CreatePlaceUseCase createPlaceUseCase,
                           UpdatePlaceDetailsUseCase updatePlaceDetailsUseCase,
                           UpdatePlaceOpeningHoursUseCase updatePlaceOpeningHoursUseCase,
                           UpdatePlaceAddressUseCase updatePlaceAddressUseCase,
                           SavePlaceReviewUseCase savePlaceReviewUseCase,
                           GetMyReviewForPlaceUseCase getMyReviewForPlaceUseCase,
                           DeletePlaceReviewUseCase deletePlaceReviewUseCase,
                           DeletePlaceUseCase deletePlaceUseCase,
                           GetPlaceReviewsUseCase getPlaceReviewsUseCase,
                           PlacePresenter placePresenter,
                           ReviewPresenter reviewPresenter) {
        this.findPlaceByAliasNameUseCase = findPlaceByAliasNameUseCase;
        this.findPlacesByOwnerUseCase = findPlacesByOwnerUseCase;
        this.uploadPlacePhotoUseCase = uploadPlacePhotoUseCase;
        this.createPlaceUseCase = createPlaceUseCase;
        this.updatePlaceDetailsUseCase = updatePlaceDetailsUseCase;
        this.updatePlaceOpeningHoursUseCase = updatePlaceOpeningHoursUseCase;
        this.updatePlaceAddressUseCase = updatePlaceAddressUseCase;
        this.savePlaceReviewUseCase = savePlaceReviewUseCase;
        this.getMyReviewForPlaceUseCase = getMyReviewForPlaceUseCase;
        this.deletePlaceReviewUseCase = deletePlaceReviewUseCase;
        this.deletePlaceUseCase = deletePlaceUseCase;
        this.getPlaceReviewsUseCase = getPlaceReviewsUseCase;
        this.placePresenter = placePresenter;
        this.reviewPresenter = reviewPresenter;
    }
    
    @GetMapping("/public/places/by-alias/{aliasName}")
    public ResponseEntity<PlaceProfileResponseDTO> findByAliasName(
            @PathVariable(required = false) @NotBlank String aliasName) {
        var result = findPlaceByAliasNameUseCase.execute(aliasName);
        var dto = placePresenter.toPlaceProfileResponseDTO(result.place(), result.isFollowing(), result.isFavorite());
        return ResponseEntity.ok(dto);
    }

    @GetMapping("/private/places")
    public ResponseEntity<List<PlaceProfileResponseDTO>> listPlacesByOwner(
            @AuthenticationPrincipal(expression = "account.id") UUID ownerId) {
        var placesDomain = findPlacesByOwnerUseCase.execute(ownerId);
        var dto = placesDomain.stream()
                .map(place -> placePresenter.toPlaceProfileResponseDTO(place, false, false))
                .toList();
        return ResponseEntity.ok(dto);
    }

    @PatchMapping("/protected/places/{aliasName}/patch-name")
    public ResponseEntity<Void> patchPlaceDetails(
            @PathVariable(required = false) @NotBlank String aliasName,
            @RequestBody(required = false) @Valid UpdatePlaceDetailsRequestDTO dto) {
        updatePlaceDetailsUseCase.execute(aliasName, dto);
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/protected/places/{aliasName}/upload-photo")
    public ResponseEntity<PlaceProfileResponseDTO> uploadPhoto(
            @PathVariable(required = false) @NotBlank String aliasName,
            @RequestParam("file") @ValidImageFile MultipartFile file) throws IOException {
        FileInput fileInput = new FileInput(
                file.getInputStream(),
                file.getOriginalFilename(),
                file.getContentType()
        );
        var result = uploadPlacePhotoUseCase.execute(aliasName, fileInput);
        var dto = placePresenter.toPlaceProfileResponseDTO(result.place(), result.isFollowing(), result.isFavorite());
        return ResponseEntity.ok(dto);
    }

    @PostMapping("/auth/places")
    public ResponseEntity<Void> create(@RequestBody(required = false) @Valid NewPlaceDTO dto) {
        createPlaceUseCase.execute(dto);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PostMapping("/auth/places/{aliasName}/review")
    public ResponseEntity<Void> addReview(
            @PathVariable(required = false) @NotBlank String aliasName,
            @RequestBody(required = false) @Valid NewReviewRequestDTO dto) {

        savePlaceReviewUseCase.execute(
                aliasName,
                dto.rating(),
                dto.recommends(),
                dto.commentary(),
                dto.averageSpent(),
                dto.priceRange()
        );

        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @DeleteMapping("/auth/places/{aliasName}/review")
    public ResponseEntity<Void> deleteReview(
            @PathVariable(required = false) @NotBlank String aliasName) {

        deletePlaceReviewUseCase.execute(aliasName);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/auth/places/{aliasName}/my-review")
    public ResponseEntity<ReviewDTO> getMyReview(
            @PathVariable(required = false) @NotBlank String aliasName) {

        var review = getMyReviewForPlaceUseCase.execute(aliasName);
        var dto = placePresenter.toReviewDTO(review);
        return ResponseEntity.ok(dto);
    }

    @PutMapping("/protected/places/{aliasName}/opening-hours")
    public ResponseEntity<Void> updateOpeningHours(
            @PathVariable(required = false) @NotBlank String aliasName,
            @RequestBody(required = false) @Valid List<OpeningHourDTO> openingHours) {
        updatePlaceOpeningHoursUseCase.execute(aliasName, openingHours);
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/protected/places/{aliasName}/address")
    public ResponseEntity<PlaceProfileResponseDTO> updateAddress(
            @PathVariable(required = false) @NotBlank String aliasName,
            @RequestBody(required = false) @Valid NewAddressDTO addressDTO,
            @AuthenticationPrincipal(expression = "account.id") UUID accountId) {
        var result = updatePlaceAddressUseCase.execute(aliasName, addressDTO, accountId);
        var dto = placePresenter.toPlaceProfileResponseDTO(result, false, false);
        return ResponseEntity.ok(dto);
    }

    @GetMapping("/public/places/{aliasName}/reviews")
    public ResponseEntity<Page<ReviewDTO>> getPlaceReviews(
            @PathVariable(required = false) @NotBlank String aliasName,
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
        var reviewsPage = getPlaceReviewsUseCase.execute(aliasName, rating, pageable, filter);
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
