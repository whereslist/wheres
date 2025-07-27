package com.wheres.api.district.infrastructure.persistence;

import com.wheres.api.district.domain.entity.District;
import com.wheres.api.district.domain.repository.DistrictRepository;
import com.wheres.api.district.infrastructure.mapper.DistrictMapper;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;
import java.util.Optional;

@Validated
@Service
public class JpaDistrictRepository implements DistrictRepository {
    private final SpringDataDistrictRepository springDataDistrictRepository;
    private final DistrictMapper districtMapper;

    public JpaDistrictRepository(SpringDataDistrictRepository springDataDistrictRepository,
                                 DistrictMapper districtMapper) {
        this.springDataDistrictRepository = springDataDistrictRepository;
        this.districtMapper = districtMapper;
    }

    @Override
    public Optional<District> findById(Long id) {
        return springDataDistrictRepository
                .findById(id)
                .map(districtMapper::toDomain);
    }

    @Override
    public List<District> listByCity(Long cityId) {
        return springDataDistrictRepository
                .findByCityId(cityId)
                .stream()
                .map(districtMapper::toDomain)
                .toList();
    }

    @Override
    public List<District> listByCityIdAndLanguageCode(Long cityId, String languageCode) {
        return springDataDistrictRepository
                .findByCityIdAndLanguageCode(cityId, languageCode)
                .stream()
                .map(districtMapper::toDomain)
                .toList();
    }
}
