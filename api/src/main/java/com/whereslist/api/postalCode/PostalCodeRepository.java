package com.whereslist.api.postalCode;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface PostalCodeRepository extends JpaRepository<PostalCode, Long>{
	Optional<PostalCode> findByCodeAndCountryId(String code, Long countryId);
}
