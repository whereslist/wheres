package com.whereslist.api.openingHour.boundary;

import com.whereslist.api.openingHour.OpeningHourService;
import com.whereslist.api.openingHour.entity.OpeningHour;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.lang.NonNull;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class OpeningHourController {
	private final OpeningHourService openingHourService;

	public OpeningHourController(OpeningHourService openingHourService) {
		this.openingHourService = openingHourService;
	}

	@GetMapping("/public/opening-hours/by-place/{placeId}")
	public @ResponseBody List<OpeningHour> listOpeningHoursForPlace(@PathVariable @NotNull @Positive @NonNull Long placeId) {
		return openingHourService.listForPlace(placeId);
	}
/*
	@GetMapping("/public/opening-hours/by-place/{placeId}/{openingHourId}")
	public ResponseEntity<OpeningHour> findOpeningHourByIdForPlace(@PathVariable @NotNull @Positive Long placeId,
			@PathVariable @NotNull @Positive @NonNull Long openingHourId) {
		OpeningHour openingHour = openingHourService.findById(openingHourId)
				.orElseThrow(() -> new RecordNotFoundException(openingHourId));
		return ResponseEntity.ok(openingHour);
	}

	@PostMapping("/auth/opening-hours/places/{placeId}")
	public ResponseEntity<OpeningHour> createOpeningHourForPlace(@PathVariable @NotNull @Positive @NonNull Long placeId,
			@RequestBody @Valid OpeningHour openingHour) {
		OpeningHour createdOpeningHour = openingHourService.createForPlace(placeId, openingHour);
		return ResponseEntity.status(HttpStatus.CREATED).body(createdOpeningHour);
	}

	@PutMapping("/auth/opening-hours/places/{placeId}/{openingHourId}")
	public ResponseEntity<OpeningHour> updateOpeningHourForPlace(@PathVariable @NotNull @Positive @NonNull Long openingHourId,
			@PathVariable @NotNull @Positive Long placeId, @RequestBody @Valid OpeningHour openingHour) {
		OpeningHour updatedOpeningHour = openingHourService.update(openingHourId, openingHour);
		if (updatedOpeningHour != null) {
			return ResponseEntity.ok(updatedOpeningHour);
		} else {
			return ResponseEntity.notFound().build();
		}
	}

	@DeleteMapping("/auth/opening-hours/places/{placeId}/{openingHourId}")
	public ResponseEntity<Void> deleteOpeningHourForPlace(@PathVariable @NotNull @Positive @NonNull Long openingHourId,
			@PathVariable @NotNull @Positive @NonNull Long placeId) {
		openingHourService.deleteForPlace(openingHourId, placeId);
		return ResponseEntity.noContent().build();
	}
*/
}
