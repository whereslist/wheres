package com.whereslist.api.addressLine;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.whereslist.api.district.District;

import io.lettuce.core.dynamic.annotation.Param;

public interface AddressLineRepository extends JpaRepository<AddressLine, Long> {
	@Query("SELECT a FROM AddressLine a WHERE a.postalCode.code = :code AND a.postalCode.country.id = :countryId")
	Optional<AddressLine> findByPostalCodeAndCountryId(@Param("code") String code, @Param("countryId") Long countryId);

	List<AddressLine> findByDistrict(District district);
}
