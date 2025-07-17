package com.whereslist.api.category.application.usecase;

import com.whereslist.api.category.domain.entity.Category;
import com.whereslist.api.category.domain.repository.CategoryRepository;
import com.whereslist.api.shared.exception.RecordNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
public class FindCategoryByIdUseCase {
    private final CategoryRepository categoryRepository;

    public FindCategoryByIdUseCase(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public Category execute(Long id) {
        return categoryRepository.findById(id).orElseThrow(() -> new RecordNotFoundException(id));
    }
}
