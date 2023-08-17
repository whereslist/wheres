package com.whereslist.api.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.whereslist.api.model.OpeningHour;
import com.whereslist.api.service.OpeningHourService;

import jakarta.persistence.EntityNotFoundException;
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

	@GetMapping("/openinghours")
	public @ResponseBody List<OpeningHour> list() {
		return openingHourService.list();
	}

	@GetMapping("/establishments/{establishmentId}/openinghours")
	public @ResponseBody List<OpeningHour> listOpeningHoursForEstablishment(
			@PathVariable @NotNull @Positive Long establishmentId) {
		return openingHourService.listForEstablishment(establishmentId);
	}

	@GetMapping("/establishments/{establishmentId}/openinghours/{openingHourId}")
	public ResponseEntity<OpeningHour> findOpeningHourByIdForEstablishment(
			@PathVariable @NotNull @Positive Long establishmentId,
			@PathVariable @NotNull @Positive Long openingHourId) {
		OpeningHour openingHour = openingHourService.findById(openingHourId)
				.orElseThrow(() -> new EntityNotFoundException("OpeningHour not found with ID: " + openingHourId));
		return ResponseEntity.ok(openingHour);
	}

	@PostMapping("/establishments/{establishmentId}/openinghours")
	public ResponseEntity<OpeningHour> createOpeningHourForEstablishment(
			@PathVariable @NotNull @Positive Long establishmentId, @RequestBody @Valid OpeningHour openingHour) {
		OpeningHour createdOpeningHour = openingHourService.createForEstablishment(establishmentId, openingHour);
		return ResponseEntity.status(HttpStatus.CREATED).body(createdOpeningHour);
	}

	@PutMapping("/establishments/{establishmentId}/openinghours/{openingHourId}")
	public ResponseEntity<OpeningHour> updateOpeningHourForEstablishment(
			@PathVariable @NotNull @Positive Long openingHourId, @PathVariable @NotNull @Positive Long establishmentId,
			@RequestBody @Valid OpeningHour openingHour) {
		OpeningHour updatedOpeningHour = openingHourService.update(openingHourId, openingHour);
		if (updatedOpeningHour != null) {
			return ResponseEntity.ok(updatedOpeningHour);
		} else {
			return ResponseEntity.notFound().build();
		}

	}

	@DeleteMapping("/establishments/{establishmentId}/openinghours/{openingHourId}")
	public ResponseEntity<Void> deleteOpeningHourForEstablishment(@PathVariable @NotNull @Positive Long openingHourId,
			@PathVariable @NotNull @Positive Long establishmentId) {
		openingHourService.deleteForEstablishment(openingHourId, establishmentId);
		return ResponseEntity.noContent().build();
	}

}
