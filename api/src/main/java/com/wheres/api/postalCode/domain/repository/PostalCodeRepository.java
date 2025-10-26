package com.wheres.api.postalCode.domain.repository;

import com.wheres.api.postalCode.domain.entity.PostalCode;

import java.util.Optional;
import java.util.UUID;

public interface PostalCodeRepository {
    Optional<PostalCode> findByCodeAndCountryCode(String code, String countryCode);

    PostalCode save(PostalCode postalCode);
}
