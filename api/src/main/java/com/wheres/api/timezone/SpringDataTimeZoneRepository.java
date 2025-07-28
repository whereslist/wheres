package com.wheres.api.timezone;

import com.wheres.api.timezone.infrastructure.persistence.TimeZoneEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataTimeZoneRepository extends JpaRepository<TimeZoneEntity, Long> {
}
