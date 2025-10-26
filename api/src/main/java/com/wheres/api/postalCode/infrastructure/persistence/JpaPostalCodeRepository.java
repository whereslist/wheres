package com.wheres.api.postalCode.infrastructure.persistence;

import com.wheres.api.postalCode.domain.entity.PostalCode;
import com.wheres.api.postalCode.domain.repository.PostalCodeRepository;
import com.wheres.api.postalCode.infrastructure.mapper.PostalCodeMapper;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Repository
public class JpaPostalCodeRepository implements PostalCodeRepository {
    private final SpringDataPostalCodeRepository springDataPostalCodeRepository;
    private final PostalCodeMapper postalCodeMapper;

    public JpaPostalCodeRepository(SpringDataPostalCodeRepository springDataPostalCodeRepository,
                                   PostalCodeMapper postalCodeMapper) {
        this.springDataPostalCodeRepository = springDataPostalCodeRepository;
        this.postalCodeMapper = postalCodeMapper;
    }

    @Override
    public Optional<PostalCode> findByCodeAndCountryCode(String code, String countryCode) {
        return springDataPostalCodeRepository.findByCodeAndCountryCode(code, countryCode)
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