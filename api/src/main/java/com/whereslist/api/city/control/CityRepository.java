package com.whereslist.api.city.control;

import com.whereslist.api.city.entity.City;
import com.whereslist.api.state.entity.State;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CityRepository extends JpaRepository<City, Long> {
	@Query("SELECT c FROM City c WHERE c.state = :state")
	List<City> findByState(State state);
	
	@Query("SELECT c FROM City c " + "JOIN c.text t " + "JOIN t.translations tr "
			+ "WHERE tr.language.languageCode = :languageCode")
	List<City> findByTextTranslationsLanguageLanguageCode(@Param("languageCode") String languageCode);

	@Query("SELECT c FROM City c " + "JOIN c.state s " + "JOIN c.text t " + "JOIN t.translations tr "
			+ "WHERE s = :state AND tr.language.languageCode = :languageCode")
	List<City> findByStateAndTextTranslationsLanguageLanguageCode(@Param("state") State state,
			@Param("languageCode") String languageCode);
}
