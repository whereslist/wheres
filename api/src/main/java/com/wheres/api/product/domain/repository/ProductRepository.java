package com.wheres.api.product.domain.repository;

import com.wheres.api.product.domain.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.wheres.api.product.application.dto.ProductListingFilter;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public interface ProductRepository {

    Product save(Product product);

    Optional<Product> findBySlug(String slug);

    Page<Product> findListedByOwnerAliasName(String ownerAliasName, Pageable pageable);
    Page<Product> findListedByOwnerAliasName(String ownerAliasName, Pageable pageable, ProductListingFilter filter);

    Page<Product> findByOwnerAccountId(UUID ownerAccountId, Pageable pageable);

    Page<Product> findAllActive(Pageable pageable);

    Page<Product> findAllActiveByQuery(String query, Pageable pageable);

    List<Product> findAll();

    List<Product> findActiveListedByOwnerAliasNameIn(Set<String> aliasNames, int limit);

    void delete(Product product);
}
