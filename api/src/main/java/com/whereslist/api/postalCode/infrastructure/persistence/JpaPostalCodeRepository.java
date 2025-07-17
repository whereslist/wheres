package com.whereslist.api.postalCode.infrastructure.persistence;

import com.whereslist.api.postalCode.domain.entity.PostalCode;
import com.whereslist.api.postalCode.domain.repository.PostalCodeRepository;
import com.whereslist.api.postalCode.infrastructure.mapper.PostalCodeMapper;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
public class JpaPostalCodeRepository implements PostalCodeRepository {
    private final SpringDataPostalCodeRepository springDataPostalCodeRepository;

    public JpaPostalCodeRepository(SpringDataPostalCodeRepository springDataPostalCodeRepository) {
        this.springDataPostalCodeRepository = springDataPostalCodeRepository;
    }

    @Override
    @Transactional
    public PostalCode findPostalCodeOrSave(PostalCode postalCode) {
        return springDataPostalCodeRepository
                .findByCodeAndCountryId(postalCode.getCode(), postalCode.getCountry().getId())
                .map(PostalCodeMapper::toDomain)
                .orElseGet(() -> savePostalCode(postalCode));
    }

    private PostalCode savePostalCode(PostalCode postalCode) {
        var entity = PostalCodeMapper.toEntity(postalCode, postalCode.getCountry());
        return PostalCodeMapper.toDomain(springDataPostalCodeRepository.save(entity));
    }
}