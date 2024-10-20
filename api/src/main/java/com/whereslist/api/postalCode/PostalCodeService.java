package com.whereslist.api.postalCode;

import com.whereslist.api.country.entity.Country;
import com.whereslist.api.country.boundary.CountryService;
import com.whereslist.api.postalCode.boundary.PostalCodeRequestDTO;
import com.whereslist.api.postalCode.control.PostalCodeRepository;
import com.whereslist.api.postalCode.control.postalCodeRequestMapper;
import com.whereslist.api.postalCode.entity.PostalCode;
import com.whereslist.api.shared.exception.RecordNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
public class PostalCodeService {
	private final PostalCodeRepository postalCodeRepository;
	private final CountryService countryService;
	private final com.whereslist.api.postalCode.control.postalCodeRequestMapper postalCodeRequestMapper;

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

		return postalCodeRepository.findByCodeAndCountryId(postalCodeRequestDTO.code(), countryId).orElseGet(() -> postalCodeRepository
                .save(postalCodeRequestMapper.toPostalCode(postalCodeRequestDTO, country)));
	}

}
