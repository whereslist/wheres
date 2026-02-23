package com.wheres.api.productDocument.infrastructure.persistence;

import com.wheres.api.product.domain.entity.Product;
import com.wheres.api.productDocument.domain.repository.ProductDocumentRepository;
import com.wheres.api.productDocument.infrastructure.mapper.ProductDocumentMapper;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public class ElasticsearchProductDocumentRepository implements ProductDocumentRepository {

    private final SpringDataElasticsearchProductDocumentRepository springDataRepo;
    private final ProductDocumentMapper productDocumentMapper;

    public ElasticsearchProductDocumentRepository(
            SpringDataElasticsearchProductDocumentRepository springDataRepo,
            ProductDocumentMapper productDocumentMapper) {
        this.springDataRepo = springDataRepo;
        this.productDocumentMapper = productDocumentMapper;
    }

    @Override
    public void save(Product product) {
        springDataRepo.save(productDocumentMapper.toDocument(product));
    }

    @Override
    public void delete(UUID productId) {
        springDataRepo.deleteById(productId);
    }
}
