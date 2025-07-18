package com.wheres.api.state.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * Spring Data JPA repository for {@link StateEntity} entities.
 *
 * @author Pedro Lucas
 * @since 1.0
 */
public interface SpringDataStateRepository extends JpaRepository<StateEntity, Long> {
    @Query(
            "SELECT s FROM StateEntity s "
                    + "JOIN FETCH s.countryEntity c "
                    + "WHERE c.id = :countryId"
    )
    List<StateEntity> findByCountryId(@Param("countryId") Long countryId);

    @Query(
            "SELECT s FROM StateEntity s "
                    + "JOIN FETCH s.countryEntity c "
                    + "JOIN FETCH s.textEntity t "
                    + "JOIN FETCH t.translationEntities tr "
                    + "JOIN FETCH tr.languageEntity l "
                    + "WHERE c.id = :countryId AND l.languageCode = :languageCode"
    )
    List<StateEntity> findByCountryIdAndLanguageCode(@Param("countryId") Long countryId,
                                                     @Param("languageCode") String languageCode);

}
