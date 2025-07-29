package com.whereslist.api.categorySection.boundary;

import com.whereslist.api.categorySection.entity.CategorySection;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.NonNull;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/public/category-sections")
public class CategorySectionController {

    private final CategorySectionService categorySectionService;

    public CategorySectionController(CategorySectionService categorySectionService) {
        this.categorySectionService = categorySectionService;
    }

    @GetMapping
    public @ResponseBody List<CategorySectionResponseDTO> listByLanguage() {
        return categorySectionService.listByLanguage();
    }

    @GetMapping("/{categorySectionId}")
    public ResponseEntity<CategorySection> findById(@PathVariable @NotNull @Positive @NonNull Long categorySectionId) {
        CategorySection categorySection = categorySectionService.findById(categorySectionId);
        return ResponseEntity.ok(categorySection);
    }
}
