package com.whereslist.api.district.infrastructure.persistence;

import com.whereslist.api.district.domain.entity.District;
import com.whereslist.api.district.domain.repository.DistrictRepository;
import com.whereslist.api.district.infrastructure.mapper.DistrictMapper;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;
import java.util.Optional;

@Validated
@Service
public class JpaDistrictRepository implements DistrictRepository {
    private final SpringDataDistrictRepository springDataDistrictRepository;

    public JpaDistrictRepository(SpringDataDistrictRepository springDataDistrictRepository) {
        this.springDataDistrictRepository = springDataDistrictRepository;
    }

    @Override
    public Optional<District> findById(Long id) {
        return springDataDistrictRepository
                .findById(id)
                .map(DistrictMapper::toDomain);
    }

    @Override
    public List<District> listByCity(Long cityId) {
        return springDataDistrictRepository
                .findByCityId(cityId)
                .stream()
                .map(DistrictMapper::toDomain)
                .toList();
    }

    @Override
    public List<District> listByCityIdAndLanguageCode(Long cityId, String languageCode) {
        return springDataDistrictRepository
                .findByCityIdAndLanguageCode(cityId, languageCode)
                .stream()
                .map(DistrictMapper::toDomain)
                .toList();
    }
}
