package com.wheres.api.productDocument.infrastructure.mapper;

import com.wheres.api.product.domain.entity.Product;
import com.wheres.api.productDocument.domain.entity.ProductDocument;
import org.springframework.stereotype.Component;

@Component
public class ProductDocumentMapper {

    public ProductDocument toDocument(Product product) {
        String photoUrl = product.getPhotoUrls() != null && !product.getPhotoUrls().isEmpty()
                ? product.getPhotoUrls().get(0) : null;

        return new ProductDocument(
                product.getId(),
                product.getSlug(),
                product.getOwnerAliasName(),
                product.getTitle(),
                product.getDescription(),
                photoUrl,
                product.getPrice() != null ? product.getPrice().doubleValue() : null,
                product.getCurrency(),
                product.getCondition() != null ? product.getCondition().name() : null,
                product.getStatus() != null ? product.getStatus().name() : null,
                product.getAddressFormatted()
        );
    }
}
