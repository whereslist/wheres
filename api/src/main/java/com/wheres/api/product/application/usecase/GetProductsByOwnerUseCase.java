package com.wheres.api.product.application.usecase;

import com.wheres.api.product.application.dto.ProductListingFilter;
import com.wheres.api.product.domain.entity.Product;
import com.wheres.api.product.domain.repository.ProductRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

@Service
public class GetProductsByOwnerUseCase {

    private final ProductRepository productRepository;

    public GetProductsByOwnerUseCase(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public Page<Product> execute(String ownerAliasName, int page, int size) {
        return productRepository.findListedByOwnerAliasName(
                ownerAliasName, PageRequest.of(page, size));
    }
    
    public Page<Product> execute(String ownerAliasName, int page, int size, ProductListingFilter filter) {
        return productRepository.findListedByOwnerAliasName(ownerAliasName, PageRequest.of(page, size), filter);
    }
}
