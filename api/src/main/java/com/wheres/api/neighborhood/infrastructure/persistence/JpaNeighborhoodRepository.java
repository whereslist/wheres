package com.wheres.api.neighborhood.infrastructure.persistence;

import com.wheres.api.neighborhood.domain.entity.Neighborhood;
import com.wheres.api.neighborhood.domain.repository.NeighborhoodRepository;
import com.wheres.api.neighborhood.infrastructure.mapper.NeighborhoodMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class JpaNeighborhoodRepository implements NeighborhoodRepository {
    private final SpringDataNeighborhoodRepository springDataNeighborhoodRepository;
    private final NeighborhoodMapper neighborhoodMapper;

    public JpaNeighborhoodRepository(SpringDataNeighborhoodRepository springDataNeighborhoodRepository,
                                     NeighborhoodMapper neighborhoodMapper) {
        this.springDataNeighborhoodRepository = springDataNeighborhoodRepository;
        this.neighborhoodMapper = neighborhoodMapper;
    }

    @Override
    public Optional<Neighborhood> findById(Long id) {
        return springDataNeighborhoodRepository
                .findById(id)
                .map(neighborhoodMapper::toDomain);
    }

    @Override
    public List<Neighborhood> listByLanguageCode(String languageCode) {
        return springDataNeighborhoodRepository
                .findByLanguageCode(languageCode)
                .stream()
                .map(neighborhoodMapper::toDomain)
                .toList();
    }

    @Override
    public List<Neighborhood> list() {
        return springDataNeighborhoodRepository
                .findAll()
                .stream()
                .map(neighborhoodMapper::toDomain)
                .toList();
    }

}