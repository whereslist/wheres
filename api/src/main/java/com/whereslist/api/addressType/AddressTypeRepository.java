package com.whereslist.api.addressType;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AddressTypeRepository extends JpaRepository<AddressType, Long> {
	@Query("SELECT a FROM AddressType a " + "JOIN a.text t " + "JOIN t.translations tr "
			+ "WHERE tr.language.languageCode = :languageCode")
	List<AddressType> findByLanguageCodeForTextTranslations(@Param("languageCode") String languageCode);
}
