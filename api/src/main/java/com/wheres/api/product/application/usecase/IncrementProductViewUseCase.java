package com.wheres.api.product.application.usecase;

import com.wheres.api.product.domain.repository.ProductRepository;
import com.wheres.api.shared.exception.RecordNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class IncrementProductViewUseCase {

    private final ProductRepository productRepository;

    public IncrementProductViewUseCase(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public void execute(String slug) {
        var product = productRepository.findBySlug(slug)
                .orElseThrow(() -> new RecordNotFoundException(slug));
        product.incrementViewCount();
        productRepository.save(product);
    }
}
