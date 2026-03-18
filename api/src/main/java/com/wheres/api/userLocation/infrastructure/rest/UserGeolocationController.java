package com.wheres.api.userLocation.infrastructure.rest;

import com.wheres.api.userLocation.application.usecase.UpdateUserGeolocationUseCase;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/auth/me/location")
@Validated
public class UserGeolocationController {

    private final UpdateUserGeolocationUseCase updateUserGeolocationUseCase;

    public UserGeolocationController(UpdateUserGeolocationUseCase updateUserGeolocationUseCase) {
        this.updateUserGeolocationUseCase = updateUserGeolocationUseCase;
    }

    @PatchMapping
    public ResponseEntity<Void> updateLocation(
            @RequestParam @NotNull
            @DecimalMin(value = "-90.0") @DecimalMax(value = "90.0") BigDecimal lat,
            @RequestParam @NotNull
            @DecimalMin(value = "-180.0") @DecimalMax(value = "180.0") BigDecimal lon) {
        updateUserGeolocationUseCase.execute(lat, lon);
        return ResponseEntity.noContent().build();
    }
}
