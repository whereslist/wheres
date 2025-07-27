package com.wheres.api.place.infrastructure.persistence;

import com.wheres.api.place.domain.entity.Place;
import com.wheres.api.place.domain.repository.PlaceRepository;
import com.wheres.api.place.infrastructure.mapper.PlaceMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class JpaPlaceRepository implements PlaceRepository {

    private final SpringDataPlaceRepository springDataPlaceRepository;
    private final PlaceMapper placeMapper;

    public JpaPlaceRepository(SpringDataPlaceRepository springDataPlaceRepository,
                              PlaceMapper placeMapper) {
        this.springDataPlaceRepository = springDataPlaceRepository;
        this.placeMapper = placeMapper;
    }

    @Override
    public Place save(Place place) {
        PlaceEntity placeEntity = placeMapper.toEntity(place);
        PlaceEntity savedEntity = springDataPlaceRepository.save(placeEntity);
        return placeMapper.toDomain(savedEntity);
    }

    @Override
    public Optional<Place> findByAliasName(String aliasName) {
        return springDataPlaceRepository.findByAliasName(aliasName)
                .map(placeMapper::toDomain);
    }

    @Override
    public Optional<Place> findById(Long id) {
        return springDataPlaceRepository.findById(id)
                .map(placeMapper::toDomain);
    }

    @Override
    public List<Place> listByOwner(Long accountId) {
        return springDataPlaceRepository.findAllByAccountId(accountId)
                .stream()
                .map(placeMapper::toDomain)
                .toList();
    }

    @Override
    public void delete(Place place) {
        var placeEntity = placeMapper.toEntity(place);
        springDataPlaceRepository.delete(placeEntity);
    }
}