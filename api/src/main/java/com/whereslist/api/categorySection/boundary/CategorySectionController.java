package com.whereslist.api.categorySection;

import com.whereslist.api.shared.exception.RecordNotFoundException;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.NonNull;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/public")
public class SectionController {
    private final SectionService sectionService;
    private final SectionMapper sectionMapper;

    public SectionController(SectionService sectionService, SectionMapper sectionMapper) {
        this.sectionService = sectionService;
        this.sectionMapper = sectionMapper;
    }

    @GetMapping("/sections")
    public @ResponseBody List<SectionDTO> list() {
        return sectionService.list().stream().map(sectionMapper::toDTO).toList();
    }

    @GetMapping("/sections/{sectionId}")
    public ResponseEntity<SectionDTO> findById(@PathVariable @NotNull @Positive @NonNull Long sectionId) {
        SectionDTO sectionDTO = sectionService.findById(sectionId).map(sectionMapper::toDTO)
                .orElseThrow(() -> new RecordNotFoundException(sectionId));
        return ResponseEntity.ok(sectionDTO);
    }

    @GetMapping("/sections/lang/{languageCode}")
    public @ResponseBody List<SectionDTO> listByLanguage(@PathVariable @NotNull String languageCode,
                                                         @RequestParam(value = "lang", required = false) String langParam) {
        if (langParam != null) {
            throw new IllegalArgumentException("Request was not well informed.");
        }
        return sectionService.listByLanguage(languageCode).stream().map(sectionMapper::toDTO).toList();
    }

}
