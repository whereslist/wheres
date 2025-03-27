package com.whereslist.api.place.boundary;

import com.whereslist.api.address.entity.Address;
import com.whereslist.api.alias.boundary.AliasNameRequestDTO;
import com.whereslist.api.category.entity.Category;
import com.whereslist.api.closedDays.entity.ClosedDay;
import com.whereslist.api.openingHour.entity.OpeningHour;
import com.whereslist.api.shared.boundary.DescriptionRequestDTO;
import com.whereslist.api.shared.boundary.NameRequestDTO;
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

    private final PlaceService placeService;

    public PlaceController(PlaceService placeService) {
        this.placeService = placeService;
    }

    @GetMapping("/public/places/by-alias/{aliasName}")
    public PlaceResponseDTO findByAliasName(@PathVariable(required = false) @NotBlank String aliasName) {
        return placeService.findByAliasName(aliasName);
    }

    @GetMapping("/protected/places/{aliasName}/is-open")
    public boolean getIsOpen(@PathVariable @NotBlank String aliasName) {
        return placeService.isOpen(aliasName);
    }

    @GetMapping("/protected/places/{aliasName}/photo-url")
    public ResponseEntity<String> getPhotoUrl(@PathVariable @NotBlank String aliasName) {
        String photoUrl = placeService.getPhotoUrlByPlace(aliasName);
        if (photoUrl == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(photoUrl);
    }

    @GetMapping("/private/places")
    public List<PlaceResponseDTO> getPlacesByPlaceOwner() {
        return placeService.getPlacesByPlaceOwner();
    }

    @GetMapping("/protected/places/{aliasName}/opening-hours")
    public ResponseEntity<List<OpeningHour>> getOpeningHours(@PathVariable @NotBlank String aliasName) {
        List<OpeningHour> openingHours = placeService.getOpeningHoursByPlace(aliasName);
        if (openingHours == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(openingHours);
    }

    @GetMapping("/protected/places/{aliasName}/closed-days")
    public ResponseEntity<List<ClosedDay>> getClosedDays(@PathVariable @NotBlank String aliasName) {
        List<ClosedDay> closedDays = placeService.getClosedDaysByPlace(aliasName);
        if (closedDays == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(closedDays);
    }

    @GetMapping("/protected/places/{aliasName}/address")
    public ResponseEntity<Address> getAddress(@PathVariable @NotBlank String aliasName) {
        Address address = placeService.getAddressByPlace(aliasName);
        if (address == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(address);
    }

    @GetMapping("/protected/places/{aliasName}/category")
    public ResponseEntity<Category> getCategory(@PathVariable @NotBlank String aliasName) {
        Category category = placeService.getCategoryByPlace(aliasName);
        if (category == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(category);
    }

    @PatchMapping("/protected/places/{aliasName}/patch-name")
    public ResponseEntity<Void> patchName(@PathVariable @NotBlank String aliasName,
                                          @RequestBody(required = false) @Valid NameRequestDTO nameRequestDTO) {
        placeService.updateName(aliasName, nameRequestDTO.name());
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/protected/places/{aliasName}/patch-description")
    public ResponseEntity<Void> patchDescription(@PathVariable @NotBlank String aliasName,
                                                 @RequestBody(required = false) @Valid DescriptionRequestDTO descriptionRequestDTO) {
        placeService.updateDescription(aliasName, descriptionRequestDTO.description());
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/protected/places/{aliasName}/patch-alias")
    public ResponseEntity<Void> patchAliasName(@PathVariable @NotBlank String aliasName,
                                               @RequestBody(required = false) @Valid AliasNameRequestDTO aliasNameRequestDTO) {
        placeService.updateAlias(aliasName, aliasNameRequestDTO.aliasName());
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/protected/places/{aliasName}/patch-filter")
    public ResponseEntity<Void> patchFilter(@PathVariable @NotBlank String aliasName,
                                            @RequestBody(required = false) @Valid FilterRequestDTO filterRequestDTO) {
        placeService.updateFilter(aliasName, filterRequestDTO);
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/protected/places/{aliasName}/patch-category")
    public ResponseEntity<Void> patchCategory(@PathVariable @NotBlank String aliasName,
                                              @RequestBody(required = false) @Valid CategoryRequestDTO categoryRequestDTO) {
        placeService.updateCategory(aliasName, categoryRequestDTO.categoryId());
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/protected/places/{aliasName}/upload-photo")
    public ResponseEntity<String> uploadPhoto(@PathVariable @NotBlank String aliasName,
                                              @RequestParam("file") @ValidImageFile MultipartFile file) {
        String photoUrl = placeService.uploadPhoto(aliasName, file);
        return ResponseEntity.ok(photoUrl);
    }

    @PostMapping("/auth/places")
    public ResponseEntity<Void> create(@RequestBody(required = false) @Valid PlaceCreateRequestDTO placeCreateRequestDTO) {
        placeService.create(placeCreateRequestDTO);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @DeleteMapping("/private/places/{aliasName}")
    public ResponseEntity<Void> delete(@PathVariable @NotBlank String aliasName) {
        if (placeService.delete(aliasName)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

}
