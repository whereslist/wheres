package com.wheres.api.currency.infrastructure.rest;

import com.wheres.api.shared.feature.application.dto.CurrencyResponseDTO;
import com.wheres.api.shared.feature.application.usecase.GetSupportedCurrenciesUseCase;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import org.springframework.web.bind.annotation.RequestHeader;

@RestController
@RequestMapping("/api/public")
public class CurrencyController {

    private final GetSupportedCurrenciesUseCase getSupportedCurrenciesUseCase;

    public CurrencyController(GetSupportedCurrenciesUseCase getSupportedCurrenciesUseCase) {
        this.getSupportedCurrenciesUseCase = getSupportedCurrenciesUseCase;
    }

    @GetMapping("/currencies")
    public ResponseEntity<List<CurrencyResponseDTO>> getSupportedCurrencies(
            @RequestHeader(name = "Accept-Language", required = false, defaultValue = "en-US") String acceptLanguage) {
        List<CurrencyResponseDTO> currencies = getSupportedCurrenciesUseCase.execute(acceptLanguage);
        return ResponseEntity.ok(currencies);
    }
}
