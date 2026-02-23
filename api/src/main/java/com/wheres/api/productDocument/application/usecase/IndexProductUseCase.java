package com.wheres.api.productDocument.application.usecase;

import com.wheres.api.product.domain.entity.Product;
import com.wheres.api.productDocument.domain.repository.ProductDocumentRepository;
import org.springframework.stereotype.Service;

@Service
public class IndexProductUseCase {

    private final ProductDocumentRepository productDocumentRepository;

    public IndexProductUseCase(ProductDocumentRepository productDocumentRepository) {
        this.productDocumentRepository = productDocumentRepository;
    }

    public void execute(Product product) {
        productDocumentRepository.save(product);
    }
}
