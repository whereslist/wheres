package com.wheres.api.postalCode.application.usecase;

import com.wheres.api.country.application.usecase.FindCountryByIdUseCase;
import com.wheres.api.postalCode.application.dto.PostalCodeRequestDTO;
import com.wheres.api.postalCode.domain.entity.PostalCode;
import com.wheres.api.postalCode.domain.repository.PostalCodeRepository;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
public class FindPostalCodeByCodeAndCountryIdOrSaveUseCase {
    private final PostalCodeRepository postalCodeRepository;
    private final FindCountryByIdUseCase findCountryByIdUseCase;

    public FindPostalCodeByCodeAndCountryIdOrSaveUseCase(PostalCodeRepository postalCodeRepository,
                                                         FindCountryByIdUseCase findCountryByIdUseCase) {
        this.postalCodeRepository = postalCodeRepository;
        this.findCountryByIdUseCase = findCountryByIdUseCase;
    }

    public PostalCode execute(PostalCodeRequestDTO dto) {
        return postalCodeRepository.findByCodeAndCountryId(dto.code(), dto.countryId())
                .orElseGet(() -> createNewPostalCode(dto));
    }

    private PostalCode createNewPostalCode(PostalCodeRequestDTO dto) {
        var country = findCountryByIdUseCase.execute(dto.countryId());

        var newPostalCode = PostalCode.builder()
                .code(dto.code())
                .country(country)
                .build();
        return postalCodeRepository.save(newPostalCode);
    }
}
