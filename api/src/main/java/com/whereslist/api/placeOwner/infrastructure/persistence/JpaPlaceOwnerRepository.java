package com.whereslist.api.placeOwner.infrastructure.persistence;

import com.whereslist.api.account.entity.Account;
import com.whereslist.api.account.entity.Role;
import com.whereslist.api.placeOwner.domain.entity.PlaceOwner;
import com.whereslist.api.placeOwner.domain.repository.PlaceOwnerRepository;
import com.whereslist.api.placeOwner.infrastructure.mapper.PlaceOwnerMapper;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class JpaPlaceOwnerRepository implements PlaceOwnerRepository {
    private final SpringDataPlaceOwnerRepository springDataPlaceOwnerRepository;

    public JpaPlaceOwnerRepository(SpringDataPlaceOwnerRepository springDataPlaceOwnerRepository) {
        this.springDataPlaceOwnerRepository = springDataPlaceOwnerRepository;
    }

    public Optional<PlaceOwner> findById(Long ownerId) {
        return springDataPlaceOwnerRepository
                .findById(ownerId)
                .map(PlaceOwnerMapper::toDomain);
    }

    public Optional<PlaceOwner> findPlaceOwnerByAccount(Account account) {
        return springDataPlaceOwnerRepository
                .findByAccount(account)
                .map(PlaceOwnerMapper::toDomain);
    }

    public PlaceOwner create(PlaceOwner placeOwner) {
        if (placeOwner.getAccount().getRoles().contains(Role.ROLE_USER)) {
            placeOwner.getAccount().getRoles().add(Role.ROLE_PLACE_OWNER);
        }
        var entity = PlaceOwnerMapper.toEntity(placeOwner);
        var saved = springDataPlaceOwnerRepository.save(entity);
        return PlaceOwnerMapper.toDomain(saved);
    }

}
