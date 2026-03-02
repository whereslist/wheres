package com.wheres.api.shared.feature.application.usecase;

import com.wheres.api.shared.feature.application.dto.CurrencyResponseDTO;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Currency;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

@Service
public class GetSupportedCurrenciesUseCase {

    public List<CurrencyResponseDTO> execute(String acceptLanguage) {
        // For simplicity, defining a fixed list of common currencies.
        // In a real application, this could come from a configuration or a dedicated service.
        List<String> supportedCurrencyCodes = Arrays.asList("USD", "EUR", "GBP", "JPY", "BRL");

        // Parse the acceptLanguage string to a Locale
        // Example: "pt-BR", "en-US"
        Locale clientLocale;
        try {
            clientLocale = Locale.forLanguageTag(acceptLanguage);
        } catch (Exception e) {
            // Fallback to default locale if parsing fails
            clientLocale = Locale.getDefault();
            System.err.println("Failed to parse accept-language: " + acceptLanguage + ". Falling back to default locale.");
        }

        final Locale localeToUse = clientLocale; // Make it effectively final

        return supportedCurrencyCodes.stream()
                .map(code -> {
                    Currency currency = Currency.getInstance(code);
                    return new CurrencyResponseDTO(
                            currency.getCurrencyCode(),
                            currency.getSymbol(localeToUse), // Use localeToUse
                            currency.getDisplayName(localeToUse) // Use localeToUse
                    );
                })
                .collect(Collectors.toList());
    }
}
