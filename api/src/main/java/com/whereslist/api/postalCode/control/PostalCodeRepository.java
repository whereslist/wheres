package com.whereslist.api.postalCode.control;

import com.whereslist.api.postalCode.entity.PostalCode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PostalCodeRepository extends JpaRepository<PostalCode, Long>{
	Optional<PostalCode> findByCodeAndCountryId(String code, Long countryId);
}
