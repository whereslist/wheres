package com.wheres.api.communityAlert.application.dto;

import com.wheres.api.communityAlert.domain.model.CommunityAlertType;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record CreateCommunityAlertRequestDTO(
        @NotNull CommunityAlertType type,
        @Size(max = 280) String description,
        String photoUrl,
        @NotNull @DecimalMin("-90.0") @DecimalMax("90.0") BigDecimal latitude,
        @NotNull @DecimalMin("-180.0") @DecimalMax("180.0") BigDecimal longitude,
        @Size(max = 255) String locationLabel
) {}
