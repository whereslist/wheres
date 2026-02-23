package com.wheres.api.product.application.usecase;

import com.wheres.api.account.domain.gateway.AccountGateway;
import com.wheres.api.product.domain.entity.Product;
import com.wheres.api.product.domain.repository.ProductRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class GetMyProductsUseCase {

    private final ProductRepository productRepository;
    private final AccountGateway accountGateway;

    public GetMyProductsUseCase(ProductRepository productRepository, AccountGateway accountGateway) {
        this.productRepository = productRepository;
        this.accountGateway = accountGateway;
    }

    public Page<Product> execute(int page, int size) {
        UUID accountId = accountGateway.getSessionAccount()
                .orElseThrow(() -> new IllegalStateException("User must be authenticated"))
                .getId();
        return productRepository.findByOwnerAccountId(accountId, PageRequest.of(page, size));
    }
}
