package com.wheres.api.place.infrastructure.persistence;

import com.wheres.api.place.domain.entity.Place;
import com.wheres.api.place.domain.repository.PlaceRepository;
import com.wheres.api.place.infrastructure.mapper.PlaceMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class JpaPlaceRepository implements PlaceRepository {

    private static final Logger logger = LoggerFactory.getLogger(JpaPlaceRepository.class);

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
    public Optional<Place> findById(UUID id) {
        return springDataPlaceRepository.findById(id)
                .map(placeMapper::toDomain);
    }

    @Override
    public Optional<UUID> findIdByAliasName(String aliasName) {
        return springDataPlaceRepository.findIdByAliasEntity_AliasName(aliasName);
    }

    @Override
    public List<Place> listByOwner(UUID accountId) {
        return springDataPlaceRepository.findAllByAccountId(accountId)
                .stream()
                .map(placeMapper::toDomain)
                .toList();
    }

    @Override
    public List<Place> findAll() {
        return springDataPlaceRepository.findAll()
                .stream()
                .peek(entity -> logger.debug("PlaceEntity from DB: {} - score: {}, priceRange: {}",
                        entity.getAliasEntity() != null ? entity.getAliasEntity().getAliasName() : "unknown",
                        entity.getReviewSummary() != null ? entity.getReviewSummary().getScore() : null,
                        entity.getReviewSummary() != null ? entity.getReviewSummary().getPriceRange() : null))
                .map(placeMapper::toDomain)
                .toList();
    }

    @Override
    public Optional<String> findAliasNameById(UUID id) {
        return springDataPlaceRepository.findAliasNameById(id);
    }

    @Override
    public Optional<String> findPhotoUrlByAliasName(String aliasName) {
        return springDataPlaceRepository.findPhotoUrlByAliasName(aliasName);
    }

    @Override
    public void delete(Place place) {
        var placeEntity = placeMapper.toEntity(place);
        springDataPlaceRepository.delete(placeEntity);
    }
}