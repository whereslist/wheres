package com.wheres.api.postalCode.domain.repository;

import com.wheres.api.postalCode.domain.entity.PostalCode;

import java.util.Optional;

public interface PostalCodeRepository {
    Optional<PostalCode> findByCodeAndCountryId(String code, Long countryId);

    PostalCode save(PostalCode postalCode);
}
