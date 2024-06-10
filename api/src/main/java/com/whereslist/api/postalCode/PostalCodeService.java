package com.whereslist.api.postalCode;

import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import com.whereslist.api.country.Country;
import com.whereslist.api.country.CountryService;
import com.whereslist.api.shared.exception.RecordNotFoundException;

import jakarta.transaction.Transactional;

@Service
@Validated
public class PostalCodeService {
	private final PostalCodeRepository postalCodeRepository;
	private final CountryService countryService;
	private final postalCodeRequestMapper postalCodeRequestMapper;

	public PostalCodeService(PostalCodeRepository postalCodeRepository, CountryService countryService,
			postalCodeRequestMapper postalCodeRequestMapper) {
		this.postalCodeRepository = postalCodeRepository;
		this.countryService = countryService;
		this.postalCodeRequestMapper = postalCodeRequestMapper;
	}

	@Transactional
	public PostalCode findByCodeAndCountryIdOrCreate(PostalCodeRequestDTO postalCodeRequestDTO) {
		Long countryId = postalCodeRequestDTO.countryId();

		Country country = countryService.findById(countryId).orElseThrow(() -> new RecordNotFoundException(countryId));

		return postalCodeRepository.findByCodeAndCountryId(postalCodeRequestDTO.code(),countryId).map(existingPostalCode -> existingPostalCode)
				.orElseGet(() -> postalCodeRepository
						.save(postalCodeRequestMapper.toPostalCode(postalCodeRequestDTO, country)));
	}

}
