package com.whereslist.api.nationality.boundary;

import com.whereslist.api.nationality.control.NationalityResponseMapper;
import com.whereslist.api.nationality.NationalityService;
import com.whereslist.api.nationality.entity.Nationality;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.NonNull;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/public/nationalities")
public class NationalityController {
	private final NationalityService nationalityService;
	private final NationalityResponseMapper nationalityResponseMapper;

	public NationalityController(NationalityService nationalityService,
			NationalityResponseMapper nationalityResponseMapper) {
		this.nationalityService = nationalityService;
		this.nationalityResponseMapper = nationalityResponseMapper;
	}

	@GetMapping
	public @ResponseBody List<NationalityResponseDTO> list() {
		return nationalityService.list().stream().map(nationalityResponseMapper::toDTO).toList();
	}

	@GetMapping("/{nationalityId}")
	public ResponseEntity<Nationality> findById(@PathVariable @NotNull @Positive @NonNull Long nationalityId) {
		Nationality nationality = nationalityService.findById(nationalityId);
		return ResponseEntity.ok(nationality);
	}

	@GetMapping("/lang/{languageCode}")
	public @ResponseBody List<NationalityResponseDTO> listByLanguage(@PathVariable @NotNull String languageCode,
			@RequestParam(value = "lang", required = false) String langParam) {
		if (langParam != null) {
			throw new IllegalArgumentException("Request was not well informed.");
		}
		return nationalityService.listByLanguage(languageCode).stream().map(nationalityResponseMapper::toDTO).toList();
	}
}
