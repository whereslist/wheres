package com.whereslist.api.openingHour.infrastructure.persistence;

import com.whereslist.api.openingHour.domain.entity.OpeningHour;
import com.whereslist.api.openingHour.domain.repository.OpeningHourRepository;
import com.whereslist.api.openingHour.infrastructure.mapper.OpeningHourMapper;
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