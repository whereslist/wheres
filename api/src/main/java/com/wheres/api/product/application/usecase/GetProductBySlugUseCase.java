package com.wheres.api.product.application.usecase;

import com.wheres.api.product.domain.entity.Product;
import com.wheres.api.product.domain.repository.ProductRepository;
import com.wheres.api.shared.exception.RecordNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class GetProductBySlugUseCase {

    private final ProductRepository productRepository;

    public GetProductBySlugUseCase(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public Product execute(String slug) {
        return productRepository.findBySlug(slug)
                .orElseThrow(() -> new RecordNotFoundException(slug));
    }
}
