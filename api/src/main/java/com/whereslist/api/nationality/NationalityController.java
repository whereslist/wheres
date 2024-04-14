package com.whereslist.api.nationality;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.lang.NonNull;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.whereslist.api.shared.exception.RecordNotFoundException;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@RestController
@RequestMapping("/api/public/nationalities")
public class NationalityController {
	private final NationalityService nationalityService;
	private final NationalityResponseMapper nationalityResponseMapper;

	public NationalityController(NationalityService nationalityService, NationalityResponseMapper nationalityResponseMapper) {
		this.nationalityService = nationalityService;
		this.nationalityResponseMapper = nationalityResponseMapper;
	}

	@GetMapping
	public @ResponseBody List<NationalityResponseDTO> list() {
		return nationalityService.list().stream().map(nationalityResponseMapper::toDTO).toList();
	}

	@GetMapping("/{nationalityId}")
	public ResponseEntity<Nationality> findById(@PathVariable @NotNull @Positive @NonNull Long nationalityId) {
		Nationality nationality = nationalityService.findById(nationalityId)
				.orElseThrow(() -> new RecordNotFoundException(nationalityId));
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
