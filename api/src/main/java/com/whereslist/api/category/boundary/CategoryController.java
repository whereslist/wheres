package com.whereslist.api.category.boundary;

import com.whereslist.api.category.CategoryDTO;
import com.whereslist.api.category.CategoryMapper;
import com.whereslist.api.category.CategoryService;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.lang.NonNull;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/public")
public class CategoryController {

    private final CategoryService categoryService;
    private final CategoryMapper categoryMapper;

    public CategoryController(CategoryService categoryService, CategoryMapper categoryMapper) {
        this.categoryService = categoryService;
        this.categoryMapper = categoryMapper;
    }

    @GetMapping("/categories")
    public @ResponseBody List<CategoryDTO> list() {
        return categoryService.list().stream().map(categoryMapper::toDTO).toList();
    }

    /*
        @GetMapping("/categories/{categoryId}")
        public ResponseEntity<CategoryDTO> findById(@PathVariable @NotNull @Positive @NonNull Long categoryId) {
            CategoryDTO category = categoryService.findById(categoryId).map(categoryMapper::toPersonDTO)
                    .orElseThrow(() -> new RecordNotFoundException(categoryId));
            return ResponseEntity.ok(category);
        }
    */
    @GetMapping("/categories/lang/{languageCode}")
    public @ResponseBody List<CategoryDTO> listByLanguage(@PathVariable @NotNull String languageCode,
                                                          @RequestParam(value = "lang", required = false) String langParam) {
        if (langParam != null) {
            throw new IllegalArgumentException("Request was not well informed.");
        }
        return categoryService.listByLanguage(languageCode).stream().map(categoryMapper::toDTO).toList();
    }

    @GetMapping("/sections/{sectionId}/divisions/{divisionId}/categories")
    public @ResponseBody List<CategoryDTO> listByDivision(@PathVariable @NotNull @Positive Long sectionId,
                                                          @PathVariable @NotNull @Positive @NonNull Long divisionId) {
        return categoryService.listByDivision(divisionId).stream().map(categoryMapper::toDTO).toList();
    }

    /*
        @GetMapping("/sections/{sectionId}/divisions/{divisionId}/categories/{categoryId}")
        public ResponseEntity<CategoryDTO> findByDivisionAndId(@PathVariable @NotNull @Positive Long sectionId,
                @PathVariable @NotNull @Positive Long divisionId, @PathVariable @NotNull @Positive @NonNull Long categoryId) {
            CategoryDTO category = categoryService.findById(categoryId).map(categoryMapper::toPersonDTO)
                    .orElseThrow(() -> new RecordNotFoundException(categoryId));
            return ResponseEntity.ok(category);
        }
    */
    @GetMapping("/sections/{sectionId}/divisions/{divisionId}/categories/lang/{languageCode}")
    public @ResponseBody List<CategoryDTO> listByDivisionAndLanguage(@PathVariable @NotNull @Positive Long sectionId,
                                                                     @PathVariable @NotNull @Positive @NonNull Long divisionId, @PathVariable @NotNull String languageCode,
                                                                     @RequestParam(value = "lang", required = false) String langParam) {
        return categoryService.listByDivisionAndLanguage(divisionId, languageCode).stream().map(categoryMapper::toDTO)
                .toList();
    }

}
