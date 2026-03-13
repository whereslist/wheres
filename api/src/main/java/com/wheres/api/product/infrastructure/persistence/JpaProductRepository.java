package com.wheres.api.product.infrastructure.persistence;

import com.wheres.api.product.domain.entity.Product;
import com.wheres.api.product.domain.repository.ProductRepository;
import com.wheres.api.product.infrastructure.mapper.ProductMapper;
import com.wheres.api.product.application.dto.ProductListingFilter;

import com.wheres.api.product.infrastructure.persistence.ProductSpecifications;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import org.springframework.data.domain.Pageable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Repository
public class JpaProductRepository implements ProductRepository {

    private final SpringDataProductRepository springDataProductRepository;
    private final ProductMapper productMapper;

    public JpaProductRepository(
            SpringDataProductRepository springDataProductRepository,
            ProductMapper productMapper) {
        this.springDataProductRepository = springDataProductRepository;
        this.productMapper = productMapper;
    }

    @Override
    public Product save(Product product) {
        ProductEntity entity = productMapper.toEntity(product);
        setPhotos(entity, product.getPhotoUrls());
        ProductEntity saved = springDataProductRepository.save(entity);
        return productMapper.toDomain(saved);
    }

    @Override
    public Optional<Product> findBySlug(String slug) {
        return springDataProductRepository.findBySlug(slug)
                .map(productMapper::toDomain);
    }

    @Override
    public Page<Product> findListedByOwnerAliasName(String ownerAliasName, Pageable pageable) {
        return springDataProductRepository
                .findByOwnerAlias_AliasNameAndListedOnProfileTrueOrderByCreatedAtDesc(ownerAliasName, pageable)
                .map(productMapper::toDomain);
    }

    @Override
    public Page<Product> findListedByOwnerAliasName(String ownerAliasName, Pageable pageable, ProductListingFilter filter) {
        var spec = ProductSpecifications.listedByOwnerAliasWithFilter(ownerAliasName, filter);
        return springDataProductRepository.findAll(spec, pageable)
                .map(productMapper::toDomain);
    }

    @Override
    public Page<Product> findByOwnerAccountId(UUID ownerAccountId, Pageable pageable) {
        return springDataProductRepository
                .findByOwnerAccountIdOrderByCreatedAtDesc(ownerAccountId, pageable)
                .map(productMapper::toDomain);
    }

    @Override
    public Page<Product> findAllActive(Pageable pageable) {
        return springDataProductRepository.findAllActive(pageable)
                .map(productMapper::toDomain);
    }

    @Override
    public Page<Product> findAllActiveByQuery(String query, Pageable pageable) {
        return springDataProductRepository.findAllActiveByQuery(query, pageable)
                .map(productMapper::toDomain);
    }

    @Override
    public List<Product> findAll() {
        return springDataProductRepository.findAll().stream()
                .map(productMapper::toDomain)
                .toList();
    }

    @Override
    public List<Product> findActiveListedByOwnerAliasNameIn(Set<String> aliasNames, int limit) {
        if (aliasNames == null || aliasNames.isEmpty()) return List.of();
        return springDataProductRepository.findActiveListedByOwnerAliasNameIn(aliasNames, Pageable.ofSize(limit))
                .stream()
                .map(productMapper::toDomain)
                .toList();
    }

    @Override
    public void delete(Product product) {
        springDataProductRepository.findBySlug(product.getSlug())
                .ifPresent(springDataProductRepository::delete);
    }

    private void setPhotos(ProductEntity entity, List<String> photoUrls) {
        if (entity.getPhotos() == null) {
            entity.setPhotos(new ArrayList<>());
        }
        entity.getPhotos().clear();
        if (photoUrls == null) return;
        for (int i = 0; i < photoUrls.size(); i++) {
            ProductPhotoEntity photo = new ProductPhotoEntity();
            photo.setProduct(entity);
            photo.setUrl(photoUrls.get(i));
            photo.setDisplayOrder(i);
            entity.getPhotos().add(photo);
        }
    }
}
