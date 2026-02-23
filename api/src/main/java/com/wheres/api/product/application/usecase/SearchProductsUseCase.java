package com.wheres.api.product.application.usecase;

import com.wheres.api.product.domain.entity.Product;
import com.wheres.api.product.domain.repository.ProductRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

@Service
public class SearchProductsUseCase {

    private final ProductRepository productRepository;

    public SearchProductsUseCase(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public Page<Product> execute(String query, int page, int size) {
        PageRequest pageable = PageRequest.of(page, size);
        if (query == null || query.isBlank()) {
            return productRepository.findAllActive(pageable);
        }
        return productRepository.findAllActiveByQuery(query.trim(), pageable);
    }
}
