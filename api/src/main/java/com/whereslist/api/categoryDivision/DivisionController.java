package com.whereslist.api.categoryDivision;

import com.whereslist.api.shared.exception.RecordNotFoundException;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.NonNull;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/public")
public class DivisionController {
	private final DivisionService divisionService;
	private final DivisionMapper divisionMapper;

	public DivisionController(DivisionService divisionService,DivisionMapper divisionMapper) {
		this.divisionService = divisionService;
		this.divisionMapper = divisionMapper;
	}

	@GetMapping("/divisions")
	public @ResponseBody List<DivisionDTO> list() {
		return divisionService.list().stream().map(divisionMapper::toDTO).toList();
	}
	
	@GetMapping("/divisions/{divisionId}")
	public ResponseEntity<DivisionDTO> findById(@PathVariable @NotNull @Positive @NonNull Long divisionId) {
		DivisionDTO divisionDTO = divisionService.findById(divisionId).map(divisionMapper::toDTO)
				.orElseThrow(() -> new RecordNotFoundException(divisionId));
		return ResponseEntity.ok(divisionDTO);
	}

	@GetMapping("/divisions/lang/{languageCode}")
	public @ResponseBody List<DivisionDTO> listByLanguage(@PathVariable @NotNull String languageCode,
			@RequestParam(value = "lang", required = false) String langParam) {
		if (langParam != null) {
			throw new IllegalArgumentException("Request was not well informed.");
		}
		return divisionService.listByLanguage(languageCode).stream().map(divisionMapper::toDTO).toList();
	}

	@GetMapping("/sections/{sectionId}/divisions")
	public @ResponseBody List<DivisionDTO> listBySection(@PathVariable @NotNull @Positive @NonNull Long sectionId) {
		return divisionService.listBySection(sectionId).stream().map(divisionMapper::toDTO).toList();
	}

	@GetMapping("/sections/{sectionId}/divisions/lang/{languageCode}")
	public @ResponseBody List<DivisionDTO> listBySectionAndLanguage(@PathVariable @NotNull @Positive @NonNull Long sectionId, @PathVariable @NotNull String languageCode,
			@RequestParam(value = "lang", required = false) String langParam) {
		return divisionService.listBySectionAndLanguage(sectionId, languageCode).stream().map(divisionMapper::toDTO).toList();
	}

	@GetMapping("/sections/{sectionId}/divisions/{divisionId}")
	public ResponseEntity<DivisionDTO> findBySectionAndId(@PathVariable @NotNull @Positive Long sectionId, @PathVariable @NotNull @Positive @NonNull Long divisionId) {
		DivisionDTO divisionDTO = divisionService.findById(divisionId).map(divisionMapper::toDTO)
				.orElseThrow(() -> new RecordNotFoundException(divisionId));
		return ResponseEntity.ok(divisionDTO);
	}
}
