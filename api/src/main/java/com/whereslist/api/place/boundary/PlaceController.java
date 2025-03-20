package com.whereslist.api.place.boundary;

import com.whereslist.api.address.entity.Address;
import com.whereslist.api.alias.boundary.AliasNameRequestDTO;
import com.whereslist.api.category.entity.Category;
import com.whereslist.api.closedDays.entity.ClosedDay;
import com.whereslist.api.openingHour.entity.OpeningHour;
import com.whereslist.api.place.entity.Place;
import com.whereslist.api.shared.validation.annotation.ValidImageFile;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.NonNull;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api")
public class PlaceController {

    private final PlaceService placeService;

    public PlaceController(PlaceService placeService) {
        this.placeService = placeService;
    }

    @GetMapping("/public/places/by-alias/{aliasName}")
    public PlaceResponseDTO findByAliasName(@PathVariable(required = false) @NotBlank String aliasName) {
        return placeService.findByAliasName(aliasName);
    }

    @GetMapping("/public/places/{placeId}")
    public ResponseEntity<Place> findById(@PathVariable(required = false) @NotNull @Positive @NonNull Long placeId) {
        return placeService.findById(placeId).map(recordFound -> ResponseEntity.ok().body(recordFound))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/public/places/{placeId}/is-open")
    public boolean getIsOpen(@PathVariable(required = false) @NotNull @Positive @NonNull Long placeId) {
        return placeService.isOpen(placeId);
    }

    @GetMapping("/public/places/{placeId}/photo-url")
    public ResponseEntity<String> getPhotoUrl(@PathVariable(required = false) @NotNull @Positive @NonNull Long placeId) {
        String photoUrl = placeService.getPhotoUrlByPlaceId(placeId);
        if (photoUrl == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(photoUrl);
    }

    @GetMapping("/private/places")
    public List<Place> getPlacesByPlaceOwner() {
        return placeService.getPlacesByPlaceOwner();
    }

    @GetMapping("/auth/places/{placeId}/opening-hours")
    public ResponseEntity<List<OpeningHour>> getOpeningHours(@PathVariable(required = false) @NotNull @Positive @NonNull Long placeId) {
        List<OpeningHour> openingHours = placeService.getOpeningHoursByPlaceId(placeId);
        if (openingHours == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(openingHours);
    }

    @GetMapping("/auth/places/{placeId}/closed-days")
    public ResponseEntity<List<ClosedDay>> getClosedDays(@PathVariable(required = false) @NotNull @Positive @NonNull Long placeId) {
        List<ClosedDay> closedDays = placeService.getClosedDaysByPlaceId(placeId);
        if (closedDays == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(closedDays);
    }

    @GetMapping("/auth/places/{placeId}/address")
    public ResponseEntity<Address> getAddress(@PathVariable(required = false) @NotNull @Positive @NonNull Long placeId) {
        Address address = placeService.getAddressByPlaceId(placeId);
        if (address == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(address);
    }

    @GetMapping("/auth/places/{placeId}/category")
    public ResponseEntity<Category> getCategory(@PathVariable(required = false) @NotNull @Positive @NonNull Long placeId) {
        Category category = placeService.getCategoryByPlaceId(placeId);
        if (category == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(category);
    }

    @PatchMapping("/auth/places/{placeId}/patch-name")
    public ResponseEntity<Void> patchName(@PathVariable(required = false) @NotNull @Positive @NonNull Long placeId,
                                          @RequestBody(required = false) @Valid NameRequestDTO nameRequestDTO) {
        placeService.updateName(placeId, nameRequestDTO.name());
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/auth/places/{placeId}/patch-alias")
    public ResponseEntity<Void> patchAliasName(@PathVariable(required = false) @NotNull @Positive @NonNull Long placeId,
                                               @RequestBody(required = false) @Valid AliasNameRequestDTO aliasNameRequestDTO) {
        placeService.updateAlias(placeId, aliasNameRequestDTO.aliasName());
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/auth/places/{placeId}/patch-filter")
    public ResponseEntity<Void> patchFilter(@PathVariable(required = false) @NotNull @Positive @NonNull Long placeId,
                                            @RequestBody(required = false) @Valid FilterRequestDTO filterRequestDTO) {
        placeService.updateFilter(placeId, filterRequestDTO);
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/auth/places/{placeId}/patch-category")
    public ResponseEntity<Void> patchCategory(@PathVariable(required = false) @NotNull @Positive @NonNull Long placeId,
                                              @RequestBody(required = false) @Valid CategoryRequestDTO categoryRequestDTO) {
        placeService.updateCategory(placeId, categoryRequestDTO.categoryId());
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/protected/places/{placeId}/upload-photo")
    public ResponseEntity<String> uploadPhoto(@PathVariable(required = false) @NotNull @Positive @NonNull Long placeId,
                                              @RequestParam("file") @ValidImageFile MultipartFile file) {
        String photoUrl = placeService.uploadPhoto(placeId, file);
        return ResponseEntity.ok(photoUrl);
    }

    @PostMapping("/auth/places")
    public ResponseEntity<Void> create(@RequestBody(required = false) @Valid PlaceCreateRequestDTO placeCreateRequestDTO) {
        placeService.create(placeCreateRequestDTO);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @DeleteMapping("/private/places/{placeId}")
    public ResponseEntity<Void> delete(@PathVariable(required = false) @NotNull @Positive @NonNull Long placeId) {
        if (placeService.delete(placeId)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

}
