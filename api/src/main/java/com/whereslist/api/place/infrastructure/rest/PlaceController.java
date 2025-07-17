package com.whereslist.api.place.infrastructure.rest;

import com.whereslist.api.address.infrastructure.persistence.AddressEntity;
import com.whereslist.api.alias.application.dto.AliasNameRequestDTO;
import com.whereslist.api.category.infrastructure.persistence.CategoryEntity;
import com.whereslist.api.openingHour.infrastructure.persistence.ClosedDayEntity;
import com.whereslist.api.openingHour.infrastructure.persistence.OpeningHourEntity;
import com.whereslist.api.place.application.dto.CategoryRequestDTO;
import com.whereslist.api.place.application.dto.FilterRequestDTO;
import com.whereslist.api.place.application.dto.PlaceCreateRequestDTO;
import com.whereslist.api.place.application.dto.PlaceResponseDTO;
import com.whereslist.api.place.application.usecase.*;
import com.whereslist.api.shared.application.dto.DescriptionRequestDTO;
import com.whereslist.api.shared.application.dto.NameRequestDTO;
import com.whereslist.api.shared.util.ResponseEntityUtil;
import com.whereslist.api.shared.validation.annotation.ValidImageFile;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api")
public class PlaceController {
    private final FindPlaceByAliasNameUseCase findPlaceByAliasNameUseCase;
    private final IsPlaceOpenUseCase isPlaceOpenUseCase;
    private final GetPhotoUrlByPlaceUseCase getPhotoUrlByPlaceUseCase;
    private final GetPlacesByPlaceOwnerUseCase getPlacesByPlaceOwnerUseCase;
    private final GetPlaceOpeningHoursByPlaceUseCase getPlaceOpeningHoursByPlaceUseCase;
    private final GetPlaceClosedDaysByPlaceUseCase getPlaceClosedDaysByPlaceUseCase;
    private final GetPlaceAddressByPlaceUseCase getPlaceAddressByPlaceUseCase;
    private final GetPlaceCategoryByPlaceUseCase getPlaceCategoryByPlaceUseCase;
    private final UpdatePlaceNameUseCase updatePlaceNameUseCase;
    private final UpdatePlaceDescriptionUseCase updatePlaceDescriptionUseCase;
    private final UpdatePlaceAliasUseCase updatePlaceAliasUseCase;
    private final UpdatePlaceFilterUseCase updatePlaceFilterUseCase;
    private final UpdatePlaceCategoryUseCase updatePlaceCategoryUseCase;
    private final UploadPlacePhotoUseCase uploadPlacePhotoUseCase;
    private final CreatePlaceUseCase createPlaceUseCase;
    private final DeletePlaceUseCase deletePlaceUseCase;

    public PlaceController(FindPlaceByAliasNameUseCase findPlaceByAliasNameUseCase,
                           IsPlaceOpenUseCase isPlaceOpenUseCase,
                           GetPhotoUrlByPlaceUseCase getPhotoUrlByPlaceUseCase,
                           GetPlacesByPlaceOwnerUseCase getPlacesByPlaceOwnerUseCase,
                           GetPlaceOpeningHoursByPlaceUseCase getPlaceOpeningHoursByPlaceUseCase,
                           GetPlaceClosedDaysByPlaceUseCase getPlaceClosedDaysByPlaceUseCase,
                           GetPlaceAddressByPlaceUseCase getPlaceAddressByPlaceUseCase,
                           GetPlaceCategoryByPlaceUseCase getPlaceCategoryByPlaceUseCase,
                           UpdatePlaceNameUseCase updatePlaceNameUseCase,
                           UpdatePlaceDescriptionUseCase updatePlaceDescriptionUseCase,
                           UpdatePlaceAliasUseCase updatePlaceAliasUseCase,
                           UpdatePlaceFilterUseCase updatePlaceFilterUseCase,
                           UpdatePlaceCategoryUseCase updatePlaceCategoryUseCase,
                           UploadPlacePhotoUseCase uploadPlacePhotoUseCase,
                           CreatePlaceUseCase createPlaceUseCase,
                           DeletePlaceUseCase deletePlaceUseCase) {
        this.findPlaceByAliasNameUseCase = findPlaceByAliasNameUseCase;
        this.isPlaceOpenUseCase = isPlaceOpenUseCase;
        this.getPhotoUrlByPlaceUseCase = getPhotoUrlByPlaceUseCase;
        this.getPlacesByPlaceOwnerUseCase = getPlacesByPlaceOwnerUseCase;
        this.getPlaceOpeningHoursByPlaceUseCase = getPlaceOpeningHoursByPlaceUseCase;
        this.getPlaceClosedDaysByPlaceUseCase = getPlaceClosedDaysByPlaceUseCase;
        this.getPlaceAddressByPlaceUseCase = getPlaceAddressByPlaceUseCase;
        this.getPlaceCategoryByPlaceUseCase = getPlaceCategoryByPlaceUseCase;
        this.updatePlaceNameUseCase = updatePlaceNameUseCase;
        this.updatePlaceDescriptionUseCase = updatePlaceDescriptionUseCase;
        this.updatePlaceAliasUseCase = updatePlaceAliasUseCase;
        this.updatePlaceFilterUseCase = updatePlaceFilterUseCase;
        this.updatePlaceCategoryUseCase = updatePlaceCategoryUseCase;
        this.uploadPlacePhotoUseCase = uploadPlacePhotoUseCase;
        this.createPlaceUseCase = createPlaceUseCase;
        this.deletePlaceUseCase = deletePlaceUseCase;
    }

    @GetMapping("/public/places/by-alias/{aliasName}")
    public PlaceResponseDTO findByAliasName(@PathVariable(required = false) @NotBlank String aliasName) {
        return findPlaceByAliasNameUseCase.executeAsDto(aliasName);
    }

    @GetMapping("/protected/places/{aliasName}/is-open")
    public boolean getIsOpen(@PathVariable(required = false) @NotBlank String aliasName) {
        return isPlaceOpenUseCase.execute(aliasName);
    }

    @GetMapping("/protected/places/{aliasName}/photo-url")
    public ResponseEntity<String> getPhotoUrl(@PathVariable(required = false) @NotBlank String aliasName) {
        return ResponseEntityUtil.createResponse(() -> getPhotoUrlByPlaceUseCase.execute(aliasName));
    }

    @GetMapping("/private/places")
    public List<PlaceResponseDTO> getPlacesByPlaceOwner() {
        return getPlacesByPlaceOwnerUseCase.executeAsDto();
    }

    @GetMapping("/protected/places/{aliasName}/opening-hours")
    public ResponseEntity<List<OpeningHourEntity>> getOpeningHours(@PathVariable(required = false) @NotBlank String aliasName) {
        return ResponseEntityUtil.createResponse(() -> getPlaceOpeningHoursByPlaceUseCase.execute(aliasName));
    }

    @GetMapping("/protected/places/{aliasName}/closed-days")
    public ResponseEntity<List<ClosedDayEntity>> getClosedDays(@PathVariable(required = false) @NotBlank String aliasName) {
        return ResponseEntityUtil.createResponse(() -> getPlaceClosedDaysByPlaceUseCase.execute(aliasName));
    }

    @GetMapping("/protected/places/{aliasName}/address")
    public ResponseEntity<AddressEntity> getAddress(@PathVariable(required = false) @NotBlank String aliasName) {
        return ResponseEntityUtil.createResponse(() -> getPlaceAddressByPlaceUseCase.execute(aliasName));
    }

    @GetMapping("/protected/places/{aliasName}/category")
    public ResponseEntity<CategoryEntity> getCategory(@PathVariable(required = false) @NotBlank String aliasName) {
        return ResponseEntityUtil.createResponse(() -> getPlaceCategoryByPlaceUseCase.execute(aliasName));
    }

    @PatchMapping("/protected/places/{aliasName}/patch-name")
    public ResponseEntity<Void> patchName(@PathVariable(required = false) @NotBlank String aliasName,
                                          @RequestBody(required = false) @Valid NameRequestDTO nameRequestDTO) {
        updatePlaceNameUseCase.execute(aliasName, nameRequestDTO.name());
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/protected/places/{aliasName}/patch-description")
    public ResponseEntity<Void> patchDescription(@PathVariable(required = false) @NotBlank String aliasName,
                                                 @RequestBody(required = false) @Valid DescriptionRequestDTO descriptionRequestDTO) {
        updatePlaceDescriptionUseCase.execute(aliasName, descriptionRequestDTO.description());
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/protected/places/{aliasName}/patch-alias")
    public ResponseEntity<Void> patchAliasName(@PathVariable(required = false) @NotBlank String aliasName,
                                               @RequestBody(required = false) @Valid AliasNameRequestDTO aliasNameRequestDTO) {
        updatePlaceAliasUseCase.execute(aliasName, aliasNameRequestDTO.aliasName());
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/protected/places/{aliasName}/patch-filter")
    public ResponseEntity<Void> patchFilter(@PathVariable(required = false) @NotBlank String aliasName,
                                            @RequestBody(required = false) @Valid FilterRequestDTO filterRequestDTO) {
        updatePlaceFilterUseCase.execute(aliasName, filterRequestDTO);
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/protected/places/{aliasName}/patch-category")
    public ResponseEntity<Void> patchCategory(@PathVariable(required = false) @NotBlank String aliasName,
                                              @RequestBody(required = false) @Valid CategoryRequestDTO categoryRequestDTO) {
        updatePlaceCategoryUseCase.execute(aliasName, categoryRequestDTO);
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/protected/places/{aliasName}/upload-photo")
    public ResponseEntity<String> uploadPhoto(@PathVariable(required = false) @NotBlank String aliasName,
                                              @RequestParam("file") @ValidImageFile MultipartFile file) {
        var photoUrl = uploadPlacePhotoUseCase.execute(aliasName, file);
        return ResponseEntity.ok(photoUrl);
    }

    @PostMapping("/auth/places")
    public ResponseEntity<Void> create(@RequestBody(required = false) @Valid PlaceCreateRequestDTO placeCreateRequestDTO) {
        createPlaceUseCase.execute(placeCreateRequestDTO);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @DeleteMapping("/private/places/{aliasName}")
    public ResponseEntity<Void> delete(@PathVariable(required = false) @NotBlank String aliasName) {
        if (deletePlaceUseCase.execute(aliasName)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

}
