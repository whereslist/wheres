package com.wheres.api.postalCode.infrastructure.persistence;

import com.wheres.api.postalCode.domain.entity.PostalCode;
import com.wheres.api.postalCode.domain.repository.PostalCodeRepository;
import com.wheres.api.postalCode.infrastructure.mapper.PostalCodeMapper;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.Optional;

@Service
@Validated
public class JpaPostalCodeRepository implements PostalCodeRepository {
    private final SpringDataPostalCodeRepository springDataPostalCodeRepository;
    private final PostalCodeMapper postalCodeMapper;

    public JpaPostalCodeRepository(SpringDataPostalCodeRepository springDataPostalCodeRepository,
                                   PostalCodeMapper postalCodeMapper) {
        this.springDataPostalCodeRepository = springDataPostalCodeRepository;
        this.postalCodeMapper = postalCodeMapper;
    }

    @Override
    public Optional<PostalCode> findByCodeAndCountryId(String code, Long countryId) {
        return springDataPostalCodeRepository.findByCodeAndCountryId(code, countryId)
                .map(postalCodeMapper::toDomain);
    }

    @Override
    @Transactional
    public PostalCode save(PostalCode postalCode) {
        var entity = postalCodeMapper.toEntity(postalCode);
        var savedEntity = springDataPostalCodeRepository.save(entity);
        return postalCodeMapper.toDomain(savedEntity);
    }
}