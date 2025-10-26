package com.wheres.api.timeZone.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface SpringDataTimeZoneRepository extends JpaRepository<TimeZoneEntity, String> {
    @Query(
            nativeQuery = true,
            value = """
                      SELECT *
                      FROM time_zones
                      ORDER BY (latitude - :lat) * (latitude - :lat) + (longitude - :lon) * (longitude - :lon)
                      LIMIT 1
                    """
    )
    Optional<TimeZoneEntity> findNearestByCoordinates(@Param("lat") double latitude, @Param("lon") double longitude);
}
