package com.whereslist.api.place;

import com.whereslist.api.address.Address;
import com.whereslist.api.category.Category;
import com.whereslist.api.closedDays.ClosedDay;
import com.whereslist.api.closedDays.WeeklyClosedDays;
import com.whereslist.api.openingHour.OpeningHour;
import com.whereslist.api.openingHour.WeeklyOpeningHours;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.NonNull;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class PlaceController {
    private final PlaceService placeService;

    public PlaceController(PlaceService placeService) {
        this.placeService = placeService;
    }

    @GetMapping("/public/places")
    public @ResponseBody Page<Place> list(@RequestParam(defaultValue = "0") int page) {
        int pageSize = 10;
        Pageable pageable = PageRequest.of(page, pageSize);
        return placeService.listPageable(pageable);
    }

    @GetMapping("/auth/places/current")
    public List<Place> getPlacesByPlaceOwner() {
        return placeService.getPlacesByPlaceOwner();
    }

    @GetMapping("/auth/places/{placeId}/address")
    public ResponseEntity<Address> getAddress(@PathVariable Long placeId) {
        Address address = placeService.getAddressByPlaceId(placeId);
        if (address == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(address);
    }

    @GetMapping("/auth/places/{placeId}/category")
    public ResponseEntity<Category> getCategory(@PathVariable Long placeId) {
        Category category = placeService.getCategoryByPlaceId(placeId);
        if (category == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(category);
    }

    @GetMapping("/auth/places/{placeId}/opening-hours")
    public ResponseEntity<List<OpeningHour>> getOpeningHours(@PathVariable Long placeId) {
        List<OpeningHour> openingHours = placeService.getOpeningHours(placeId);
        if (openingHours == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(openingHours);
    }

    @GetMapping("/auth/places/{placeId}/closed-days")
    public ResponseEntity<List<ClosedDay>> getClosedDays(@PathVariable Long placeId) {
        List<ClosedDay> closedDays = placeService.getClosedDays(placeId);
        if (closedDays == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(closedDays);
    }

    @GetMapping("/public/places/by-alias/{aliasName}")
    public PlaceResponseDTO findByAliasName(@PathVariable @NotBlank String aliasName) {
        return placeService.findByAliasName(aliasName);
    }

    @GetMapping("/public/places/{placeId}")
    public ResponseEntity<Place> findById(@PathVariable @NotNull @Positive @NonNull Long placeId) {
        return placeService.findById(placeId).map(recordFound -> ResponseEntity.ok().body(recordFound))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/auth/places")
    public ResponseEntity<Place> create(@RequestBody @Valid PlaceRequestDTO placeRequestDTO) {
        Place createdPlace = placeService.create(placeRequestDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdPlace);
    }

    /*
     * @PutMapping("/private/places/{placeId}") public ResponseEntity<Place>
     * update(@PathVariable @NotNull @Positive @NonNull Long placeId,
     *
     * @RequestBody @Valid Place place) { Optional<Place> updatedPlace =
     * placeService.update(placeId, place); return updatedPlace.map(recordUpdated ->
     * ResponseEntity.ok().body(recordUpdated))
     * .orElse(ResponseEntity.notFound().build()); }
     */
    @DeleteMapping("/private/places/{placeId}")
    public ResponseEntity<Void> delete(@PathVariable @NotNull @Positive @NonNull Long placeId) {
        if (placeService.delete(placeId)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

}
