package com.wheres.api.productDocument.domain.repository;

import com.wheres.api.product.domain.entity.Product;

import java.util.UUID;

public interface ProductDocumentRepository {
    void save(Product product);
    void delete(UUID productId);
}
