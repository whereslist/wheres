package com.wheres.api.sectionCategory.infrastructure.rest;

import com.wheres.api.sectionCategory.application.dto.SectionCategoryDTO;
import com.wheres.api.sectionCategory.application.usecase.FindSectionCategoryByIdUseCase;
import com.wheres.api.sectionCategory.application.usecase.ListSectionCategoryByLanguageUseCase;
import com.wheres.api.sectionCategory.infrastructure.presenter.SectionCategoryPresenter;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/public/category-sections")
public class SectionCategoryController {
    private final ListSectionCategoryByLanguageUseCase listSectionCategoryByLanguageUseCase;
    private final FindSectionCategoryByIdUseCase findSectionCategoryByIdUseCase;
    private final SectionCategoryPresenter sectionCategoryPresenter;

    public SectionCategoryController(ListSectionCategoryByLanguageUseCase listSectionCategoryByLanguageUseCase,
                                     FindSectionCategoryByIdUseCase findSectionCategoryByIdUseCase,
                                     SectionCategoryPresenter sectionCategoryPresenter) {
        this.listSectionCategoryByLanguageUseCase = listSectionCategoryByLanguageUseCase;
        this.findSectionCategoryByIdUseCase = findSectionCategoryByIdUseCase;
        this.sectionCategoryPresenter = sectionCategoryPresenter;
    }

    @GetMapping
    public ResponseEntity<List<SectionCategoryDTO>> listByLanguage() {
        var sectionCategoriesDomain = listSectionCategoryByLanguageUseCase.execute();
        var dto = sectionCategoryPresenter.toDTO(sectionCategoriesDomain);
        return ResponseEntity.ok(dto);
    }

    @GetMapping("/{categorySectionId}")
    public ResponseEntity<SectionCategoryDTO> findById(@PathVariable UUID categorySectionId) {
        var domain = findSectionCategoryByIdUseCase.execute(categorySectionId);
        var dto = sectionCategoryPresenter.toDTO(domain);
        return ResponseEntity.ok(dto);
    }
}
