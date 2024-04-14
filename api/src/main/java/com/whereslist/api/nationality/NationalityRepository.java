package com.whereslist.api.nationality;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface NationalityRepository extends JpaRepository<Nationality, Long> {
	@Query("SELECT n FROM Nationality n " + "JOIN n.text t " + "JOIN t.translations tr "
			+ "WHERE tr.language.languageCode = :languageCode")
	List<Nationality> findByLanguageCodeForTextTranslations(@Param("languageCode") String languageCode);
}
