package com.wheres.api.timeZone.infrastructure.persistence;

import com.wheres.api.timeZone.domain.entity.TimeZone;
import com.wheres.api.timeZone.domain.repository.TimeZoneRepository;
import com.wheres.api.timeZone.infrastructure.mapper.TimeZoneMapper;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.Optional;

@Repository
public class JpaTimeZoneRepository implements TimeZoneRepository {
    private final SpringDataTimeZoneRepository springDataTimezoneRepository;
    private final TimeZoneMapper timeZoneMapper;

    public JpaTimeZoneRepository(SpringDataTimeZoneRepository springDataTimezoneRepository,
                                 TimeZoneMapper timeZoneMapper) {
        this.springDataTimezoneRepository = springDataTimezoneRepository;
        this.timeZoneMapper = timeZoneMapper;
    }

    @Override
    public Optional<TimeZone> findByCoordinates(BigDecimal latitude, BigDecimal longitude) {
        return springDataTimezoneRepository.findNearestByCoordinates(latitude.doubleValue(), longitude.doubleValue())
                .map(timeZoneMapper::toDomain);
    }

    @Override
    public Optional<TimeZone> findById(String timeZoneId) {
        return springDataTimezoneRepository.findById(timeZoneId)
                .map(timeZoneMapper::toDomain);
    }

    @Override
    public TimeZone save(TimeZone timeZone) {
        var entity = timeZoneMapper.toEntity(timeZone);
        var saved = springDataTimezoneRepository.save(entity);
        return timeZoneMapper.toDomain(saved);
    }
}
