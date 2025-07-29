package com.whereslist.api.nationality.boundary;

import com.whereslist.api.nationality.entity.Nationality;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.NonNull;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/public/nationalities")
public class NationalityController {

	private final NationalityService nationalityService;

	public NationalityController(NationalityService nationalityService) {
		this.nationalityService = nationalityService;
	}

	@GetMapping
	public @ResponseBody List<NationalityResponseDTO> listByLanguage() {
		return nationalityService.listByLanguage();
	}

	@GetMapping("/{nationalityId}")
	public ResponseEntity<Nationality> findById(@PathVariable @NotNull @Positive @NonNull Long nationalityId) {
		Nationality nationality = nationalityService.findById(nationalityId);
		return ResponseEntity.ok(nationality);
	}
}
