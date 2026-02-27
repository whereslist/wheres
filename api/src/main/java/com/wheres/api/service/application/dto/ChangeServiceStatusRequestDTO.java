package com.wheres.api.service.application.dto;

import com.wheres.api.service.domain.model.ServiceStatus;
import jakarta.validation.constraints.NotNull;

public record ChangeServiceStatusRequestDTO(@NotNull ServiceStatus status) {}
