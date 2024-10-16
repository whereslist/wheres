package com.whereslist.api.placeOwner.boundary;

import com.whereslist.api.placeOwner.PlaceOwnerService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class PlaceOwnerController {
	private final PlaceOwnerService placeOwnerService;

	public PlaceOwnerController(PlaceOwnerService placeOwnerService) {
		this.placeOwnerService = placeOwnerService;
	}
/*
	@GetMapping("/private/place-owners/{ownerId}")
	public ResponseEntity<PlaceOwner> findById(@PathVariable @NotNull @Positive @NonNull Long ownerId) {
		return placeOwnerService.findById(ownerId).map(recordFound -> ResponseEntity.ok().body(recordFound))
				.orElse(ResponseEntity.notFound().build());
	}

	@PostMapping("/auth/accounts/place-owners")
	public ResponseEntity<PlaceOwner> create(@RequestBody @Valid PlaceOwnerRequestDTO placeOwnerRequestDTO) {

		PlaceOwner createdOwner = placeOwnerService.createPlace(placeOwnerRequestDTO);
		return ResponseEntity.status(HttpStatus.CREATED).body(createdOwner);
	}
*/
}
