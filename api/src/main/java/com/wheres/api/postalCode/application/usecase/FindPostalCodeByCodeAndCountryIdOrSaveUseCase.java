package com.wheres.api.postalCode.application.usecase;

import com.wheres.api.country.application.usecase.FindCountryByCountryCodeUseCase;
import com.wheres.api.postalCode.application.dto.PostalCodeDTO;
import com.wheres.api.postalCode.domain.entity.PostalCode;
import com.wheres.api.postalCode.domain.repository.PostalCodeRepository;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
public class FindPostalCodeByCodeAndCountryIdOrSaveUseCase {
    private final PostalCodeRepository postalCodeRepository;
    private final FindCountryByCountryCodeUseCase findCountryByCountryCodeUseCase;

    public FindPostalCodeByCodeAndCountryIdOrSaveUseCase(PostalCodeRepository postalCodeRepository,
                                                         FindCountryByCountryCodeUseCase findCountryByCountryCodeUseCase) {
        this.postalCodeRepository = postalCodeRepository;
        this.findCountryByCountryCodeUseCase = findCountryByCountryCodeUseCase;
    }

    public PostalCode execute(PostalCodeDTO dto) {
        return postalCodeRepository.findByCodeAndCountryCode(dto.code(), dto.countryCode())
                .orElseGet(() -> createNewPostalCode(dto));
    }

    private PostalCode createNewPostalCode(PostalCodeDTO dto) {
        var country = findCountryByCountryCodeUseCase.execute(dto.countryCode());

        var newPostalCode = PostalCode.builder()
                .code(dto.code())
                .country(country)
                .build();
        return postalCodeRepository.save(newPostalCode);
    }
}
