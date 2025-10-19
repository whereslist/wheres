package com.wheres.api.locality.infrastructure.persistence;

import com.wheres.api.locality.domain.entity.Locality;
import com.wheres.api.locality.domain.repository.LocalityRepository;
import com.wheres.api.locality.infrastructure.mapper.LocalityMapper;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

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

}
