package com.whereslist.api.controller;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.whereslist.api.model.Place;
import com.whereslist.api.service.PlaceService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@RestController
@RequestMapping("/api")
public class PlaceController {
	private final PlaceService placeService;

	public PlaceController(PlaceService placeService) {
		this.placeService = placeService;
	}

	@GetMapping("/public/places")
	public @ResponseBody Page<Place> list(Pageable pageable) {
		return placeService.listPageable(pageable);
	}

	@GetMapping("/public/places/{placeId}")
	public ResponseEntity<Place> findById(@PathVariable @NotNull @Positive Long placeId) {
		return placeService.findById(placeId).map(recordFound -> ResponseEntity.ok().body(recordFound))
				.orElse(ResponseEntity.notFound().build());
	}

	@PostMapping("/auth/places")
	public ResponseEntity<Place> create(@RequestBody @Valid Place place, Authentication authentication) {
		Place createdPlace = placeService.create(place, authentication);
		return ResponseEntity.status(HttpStatus.CREATED).body(createdPlace);
	}

	@PutMapping("/auth/places/{placeId}")
	public ResponseEntity<Place> update(@PathVariable @NotNull @Positive Long placeId,
			@RequestBody @Valid Place place, Authentication authentication) {
		Optional<Place> updatedPlace = placeService.update(placeId, place, authentication);
		return updatedPlace.map(recordUpdated -> ResponseEntity.ok().body(recordUpdated))
				.orElse(ResponseEntity.notFound().build());
	}

	@DeleteMapping("/private/places/{placeId}")
	public ResponseEntity<Void> delete(@PathVariable @NotNull @Positive Long placeId) {
		if (placeService.delete(placeId)) {
			return ResponseEntity.noContent().build();
		}
		return ResponseEntity.notFound().build();
	}

}
