package com.wheres.api.postalCode.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface SpringDataPostalCodeRepository extends JpaRepository<PostalCodeEntity, Long> {
    @Query(
            "SELECT p FROM PostalCodeEntity p " +
            "JOIN FETCH p.countryEntity c " +
            "WHERE p.code = :code " +
            "AND c.countryCode = :countryId"
    )
    Optional<PostalCodeEntity> findByCodeAndCountryCode(@Param("code") String code, @Param("countryCode") String countryCode);
}
