package com.wheres.api.product.application.usecase;

import com.wheres.api.account.domain.gateway.AccountGateway;
import com.wheres.api.product.domain.entity.Product;
import com.wheres.api.product.domain.repository.ProductRepository;
import com.wheres.api.productDocument.domain.repository.ProductDocumentRepository;
import com.wheres.api.shared.exception.RecordNotFoundException;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class DeleteProductUseCase {

    private final ProductRepository productRepository;
    private final AccountGateway accountGateway;
    private final ProductDocumentRepository productDocumentRepository;

    public DeleteProductUseCase(ProductRepository productRepository,
                                AccountGateway accountGateway,
                                ProductDocumentRepository productDocumentRepository) {
        this.productRepository = productRepository;
        this.accountGateway = accountGateway;
        this.productDocumentRepository = productDocumentRepository;
    }

    public void execute(String slug) {
        UUID accountId = accountGateway.getSessionAccount()
                .orElseThrow(() -> new IllegalStateException("User must be authenticated"))
                .getId();

        Product product = productRepository.findBySlug(slug)
                .orElseThrow(() -> new RecordNotFoundException(slug));

        if (!product.getOwnerAccountId().equals(accountId)) {
            throw new IllegalStateException("Not authorized to delete this product");
        }

        productDocumentRepository.delete(product.getId());
        productRepository.delete(product);
    }
}
