package com.whereslist.api.addressLine.control;

import com.whereslist.api.addressLine.entity.AddressLine;
import com.whereslist.api.district.entity.District;
import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AddressLineRepository extends JpaRepository<AddressLine, Long> {
	@Query("SELECT a FROM AddressLine a WHERE a.postalCode.code = :code AND a.postalCode.country.id = :countryId")
	Optional<AddressLine> findByPostalCodeAndCountryId(@Param("code") String code, @Param("countryId") Long countryId);

	List<AddressLine> findByDistrict(District district);
}
