package com.wheres.api.locality.infrastructure.persistence;

import com.wheres.api.locality.domain.entity.Locality;
import com.wheres.api.locality.domain.repository.LocalityRepository;
import com.wheres.api.locality.infrastructure.mapper.LocalityMapper;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;
import java.util.Optional;

@Validated
@Service
public class JpaLocalityRepository implements LocalityRepository {
    private final SpringDataLocalityRepository springDataLocalityRepository;
    private final LocalityMapper localityMapper;

    public JpaLocalityRepository(SpringDataLocalityRepository springDataLocalityRepository,
                                 LocalityMapper localityMapper) {
        this.springDataLocalityRepository = springDataLocalityRepository;
        this.localityMapper = localityMapper;
    }

    @Override
    public Optional<Locality> findById(Long id) {
        return springDataLocalityRepository
                .findById(id)
                .map(localityMapper::toDomain);
    }

    @Override
    public List<Locality> listByCity(Long cityId) {
        return springDataLocalityRepository
                .findByCityId(cityId)
                .stream()
                .map(localityMapper::toDomain)
                .toList();
    }

    @Override
    public List<Locality> listByCityIdAndLanguageCode(Long cityId, String languageCode) {
        return springDataLocalityRepository
                .findByCityIdAndLanguageCode(cityId, languageCode)
                .stream()
                .map(localityMapper::toDomain)
                .toList();
    }
}
