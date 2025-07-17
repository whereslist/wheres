package com.whereslist.api.postalCode.application.usecase;

import com.whereslist.api.country.application.usecase.FindCountryByIdUseCase;
import com.whereslist.api.postalCode.application.dto.PostalCodeRequestDTO;
import com.whereslist.api.postalCode.domain.entity.PostalCode;
import com.whereslist.api.postalCode.domain.repository.PostalCodeRepository;
import com.whereslist.api.postalCode.infrastructure.mapper.PostalCodeMapper;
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
        var countryId = dto.countryId();
        var country = findCountryByIdUseCase.execute(countryId);
        var postalCode = PostalCodeMapper.toDomain(dto, country);

        return postalCodeRepository.findPostalCodeOrSave(postalCode);
    }
}
