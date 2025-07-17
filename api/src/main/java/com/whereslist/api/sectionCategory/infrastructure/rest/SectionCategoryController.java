package com.whereslist.api.sectionCategory.infrastructure.rest;

import com.whereslist.api.sectionCategory.application.dto.SectionCategoryResponseDTO;
import com.whereslist.api.sectionCategory.application.usecase.FindSectionCategoryByIdUseCase;
import com.whereslist.api.sectionCategory.application.usecase.ListSectionCategoryByLanguageUseCase;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/public/category-sections")
public class SectionCategoryController {
    private final ListSectionCategoryByLanguageUseCase listSectionCategoryRepository;
    private final FindSectionCategoryByIdUseCase findSectionCategoryByIdUseCase;

    public SectionCategoryController(ListSectionCategoryByLanguageUseCase listSectionCategoryRepository,
                                     FindSectionCategoryByIdUseCase findSectionCategoryByIdUseCase) {
        this.listSectionCategoryRepository = listSectionCategoryRepository;
        this.findSectionCategoryByIdUseCase = findSectionCategoryByIdUseCase;
    }

    @GetMapping
    public List<SectionCategoryResponseDTO> listByLanguage() {
        return listSectionCategoryRepository.executeAsDto();
    }

    @GetMapping("/{categorySectionId}")
    public ResponseEntity<SectionCategoryResponseDTO> findById(@PathVariable Long categorySectionId) {
        var dto = findSectionCategoryByIdUseCase.executeAsDTO(categorySectionId);
        return ResponseEntity.ok(dto);
    }
}
