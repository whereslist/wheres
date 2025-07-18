package com.wheres.api.timezone.control;

import com.wheres.api.timezone.entity.TimeZone;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TimeZoneRepository extends JpaRepository<TimeZone, Long> {
}
