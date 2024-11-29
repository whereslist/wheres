package com.whereslist.api.categoryDivision.boundary;

import com.whereslist.api.categoryDivision.entity.CategoryDivision;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.NonNull;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/public/category-divisions")
public class CategoryDivisionController {

    private final CategoryDivisionService categoryDivisionService;

    public CategoryDivisionController(CategoryDivisionService categoryDivisionService) {
        this.categoryDivisionService = categoryDivisionService;
    }

    @GetMapping
    public List<CategoryDivisionResponseDTO> listByLanguage() {
        return categoryDivisionService.listByLanguage();
    }

    @GetMapping("/by-section/{categorySectionId}")
    public List<CategoryDivisionResponseDTO> listByCategorySectionAndLanguage(@PathVariable @NotNull @Positive @NonNull Long categorySectionId) {
        return categoryDivisionService.listByCategorySectionAndLanguage(categorySectionId);
    }

    @GetMapping("/{divisionId}")
    public ResponseEntity<CategoryDivision> findById(@PathVariable @NotNull @Positive @NonNull Long divisionId) {
        CategoryDivision categoryDivision = categoryDivisionService.findById(divisionId);
        return ResponseEntity.ok(categoryDivision);
    }

}
