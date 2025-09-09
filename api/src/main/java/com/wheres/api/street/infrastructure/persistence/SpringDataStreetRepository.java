package com.wheres.api.street.infrastructure.persistence;

import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface SpringDataStreetRepository extends JpaRepository<StreetEntity, Long> {
    @Query("SELECT s FROM StreetEntity s WHERE s.postalCodeEntity.code = :code AND s.postalCodeEntity.countryEntity.id = :countryId")
    Optional<StreetEntity> findByCodeAndCountryId(@Param("code") String code, @Param("countryId") Long countryId);

    @Query("SELECT s FROM StreetEntity s WHERE s.localityEntity.id = :localityId")
    List<StreetEntity> findByLocalityId(@Param("localityId") Long localityId);
}
