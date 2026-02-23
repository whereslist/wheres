package com.wheres.api.product.domain.event;

import com.wheres.api.product.domain.entity.Product;

public record ProductSavedEvent(Product product) {
}
