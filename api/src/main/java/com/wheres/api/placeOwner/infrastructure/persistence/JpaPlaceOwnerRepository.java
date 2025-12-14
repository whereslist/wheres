package com.wheres.api.placeOwner.infrastructure.persistence;

import com.wheres.api.placeOwner.domain.entity.PlaceOwner;
import com.wheres.api.placeOwner.domain.repository.PlaceOwnerRepository;
import com.wheres.api.placeOwner.infrastructure.mapper.PlaceOwnerMapper;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public class JpaPlaceOwnerRepository implements PlaceOwnerRepository {
    private final SpringDataPlaceOwnerRepository springDataPlaceOwnerRepository;
    private final PlaceOwnerMapper placeOwnerMapper; // Injetar o Mapper

    public JpaPlaceOwnerRepository(SpringDataPlaceOwnerRepository springDataPlaceOwnerRepository,
                                   PlaceOwnerMapper placeOwnerMapper) {
        this.springDataPlaceOwnerRepository = springDataPlaceOwnerRepository;
        this.placeOwnerMapper = placeOwnerMapper;
    }

    @Override
    public Optional<PlaceOwner> findById(Long ownerId) {
        return springDataPlaceOwnerRepository
                .findById(ownerId)
                .map(placeOwnerMapper::toDomain);
    }

    @Override
    public Optional<PlaceOwner> findByAccountId(UUID accountId) {
        return springDataPlaceOwnerRepository
                .findByAccountId(accountId)
                .map(placeOwnerMapper::toDomain);
    }

    @Override
    public PlaceOwner save(PlaceOwner placeOwner) {
        var entity = placeOwnerMapper.toEntity(placeOwner);
        var saved = springDataPlaceOwnerRepository.save(entity);
        return placeOwnerMapper.toDomain(saved);
    }

}
