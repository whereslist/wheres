package com.wheres.api.addressLine.infrastructure.persistence;

import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface SpringDataAddressLineRepository extends JpaRepository<AddressLineEntity, Long> {
    @Query("SELECT a FROM AddressLineEntity a WHERE a.postalCodeEntity.code = :code AND a.postalCodeEntity.countryEntity.id = :countryId")
    Optional<AddressLineEntity> findByCodeAndCountryId(@Param("code") String code, @Param("countryId") Long countryId);

    @Query("SELECT a FROM AddressLineEntity a WHERE a.districtEntity.id = :districtId")
    List<AddressLineEntity> findByDistrictId(@Param("districtId") Long districtId);
}
