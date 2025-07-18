package com.wheres.api.openingHour.infrastructure.persistence;

import com.wheres.api.openingHour.domain.entity.OpeningHour;
import com.wheres.api.openingHour.domain.repository.OpeningHourRepository;
import com.wheres.api.openingHour.infrastructure.mapper.OpeningHourMapper;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Repository;

@Repository
public class JpaOpeningHourRepository implements OpeningHourRepository {
    private final SpringDataOpeningHourRepository springDataOpeningHourRepository;

    public JpaOpeningHourRepository(SpringDataOpeningHourRepository springDataOpeningHourRepository) {
        this.springDataOpeningHourRepository = springDataOpeningHourRepository;
    }

    @Override
    @Transactional
    public OpeningHour save(OpeningHour openingHour) {
        var entity = OpeningHourMapper.toEntity(openingHour);
        var saved = springDataOpeningHourRepository.save(entity);
        return OpeningHourMapper.toDomain(saved);
    }

}