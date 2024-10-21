package com.whereslist.api.postalCode.control;

import com.whereslist.api.country.boundary.CountryService;
import com.whereslist.api.country.entity.Country;
import com.whereslist.api.postalCode.boundary.PostalCodeRequestDTO;
import com.whereslist.api.postalCode.boundary.PostalCodeService;
import com.whereslist.api.postalCode.entity.PostalCode;
import com.whereslist.api.shared.exception.RecordNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
public class PostalCodeServiceImpl implements PostalCodeService {

    private final PostalCodeRepository postalCodeRepository;
    private final CountryService countryService;
    private final PostalCodeRequestMapper postalCodeRequestMapper;

    public PostalCodeServiceImpl(PostalCodeRepository postalCodeRepository,
                                 CountryService countryService,
                                 PostalCodeRequestMapper postalCodeRequestMapper) {
        this.postalCodeRepository = postalCodeRepository;
        this.countryService = countryService;
        this.postalCodeRequestMapper = postalCodeRequestMapper;
    }

    @Override
    @Transactional
    public PostalCode findByCodeAndCountryIdOrCreate(PostalCodeRequestDTO postalCodeRequestDTO) {
        Long countryId = postalCodeRequestDTO.countryId();

        Country country = countryService.findById(countryId).orElseThrow(() -> new RecordNotFoundException(countryId));

        return postalCodeRepository.findByCodeAndCountryId(postalCodeRequestDTO.code(), countryId).orElseGet(() -> postalCodeRepository
                .save(postalCodeRequestMapper.toPostalCode(postalCodeRequestDTO, country)));
    }
}