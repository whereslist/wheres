package com.whereslist.api.openingHour;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.NonNull;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.whereslist.api.shared.exception.RecordNotFoundException;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@RestController
@RequestMapping("/api")
public class OpeningHourController {
	private final OpeningHourService openingHourService;

	public OpeningHourController(OpeningHourService openingHourService) {
		this.openingHourService = openingHourService;
	}

	@GetMapping("/public/openinghours")
	public @ResponseBody List<OpeningHour> list() {
		return openingHourService.list();
	}

	@GetMapping("/public/places/{placeId}/openinghours")
	public @ResponseBody List<OpeningHour> listOpeningHoursForPlace(@PathVariable @NotNull @Positive @NonNull Long placeId) {
		return openingHourService.listForPlace(placeId);
	}

	@GetMapping("/public/places/{placeId}/openinghours/{openingHourId}")
	public ResponseEntity<OpeningHour> findOpeningHourByIdForPlace(@PathVariable @NotNull @Positive Long placeId,
			@PathVariable @NotNull @Positive @NonNull Long openingHourId) {
		OpeningHour openingHour = openingHourService.findById(openingHourId)
				.orElseThrow(() -> new RecordNotFoundException(openingHourId));
		return ResponseEntity.ok(openingHour);
	}

	@PostMapping("/auth/places/{placeId}/openinghours")
	public ResponseEntity<OpeningHour> createOpeningHourForPlace(@PathVariable @NotNull @Positive @NonNull Long placeId,
			@RequestBody @Valid OpeningHour openingHour) {
		OpeningHour createdOpeningHour = openingHourService.createForPlace(placeId, openingHour);
		return ResponseEntity.status(HttpStatus.CREATED).body(createdOpeningHour);
	}

	@PutMapping("/auth/places/{placeId}/openinghours/{openingHourId}")
	public ResponseEntity<OpeningHour> updateOpeningHourForPlace(@PathVariable @NotNull @Positive @NonNull Long openingHourId,
			@PathVariable @NotNull @Positive Long placeId, @RequestBody @Valid OpeningHour openingHour) {
		OpeningHour updatedOpeningHour = openingHourService.update(openingHourId, placeId, openingHour);
		if (updatedOpeningHour != null) {
			return ResponseEntity.ok(updatedOpeningHour);
		} else {
			return ResponseEntity.notFound().build();
		}
	}

	@DeleteMapping("/auth/places/{placeId}/openinghours/{openingHourId}")
	public ResponseEntity<Void> deleteOpeningHourForPlace(@PathVariable @NotNull @Positive @NonNull Long openingHourId,
			@PathVariable @NotNull @Positive @NonNull Long placeId) {
		openingHourService.deleteForPlace(openingHourId, placeId);
		return ResponseEntity.noContent().build();
	}

}
