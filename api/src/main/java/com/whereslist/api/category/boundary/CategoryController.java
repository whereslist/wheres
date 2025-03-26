package com.whereslist.api.category.boundary;

import com.whereslist.api.category.control.CategoryServiceImpl;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.lang.NonNull;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/public/categories")
public class CategoryController {

    private final CategoryServiceImpl categoryServiceImpl;

    public CategoryController(CategoryServiceImpl categoryServiceImpl) {
        this.categoryServiceImpl = categoryServiceImpl;
    }

    @GetMapping
    public List<CategoryResponseDTO> listByLanguage() {
        return categoryServiceImpl.listByLanguage();
    }

    @GetMapping("/by-division/{divisionId}")
    public List<CategoryResponseDTO> listByDivisionAndLanguage(@PathVariable @NotNull @Positive @NonNull Long divisionId) {
        return categoryServiceImpl.listByDivisionAndLanguage(divisionId);
    }

}
