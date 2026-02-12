package com.wheres.api.timeZone.domain.repository;

import com.wheres.api.timeZone.domain.entity.TimeZone;

import java.math.BigDecimal;
import java.util.Optional;

public interface TimeZoneRepository {

    Optional<TimeZone> findByCoordinates(BigDecimal latitude, BigDecimal longitude);

    Optional<TimeZone> findById(String timeZoneId);

    TimeZone save(TimeZone timeZone);
}
