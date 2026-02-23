package com.wheres.api.product.application.dto;

import com.wheres.api.product.domain.model.ProductStatus;
import jakarta.validation.constraints.NotNull;

public record ChangeProductStatusRequestDTO(
        @NotNull ProductStatus status
) {}
