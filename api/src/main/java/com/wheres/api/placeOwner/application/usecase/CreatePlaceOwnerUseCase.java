package com.wheres.api.placeOwner.application.usecase;

import com.wheres.api.account.infrastructure.persistence.SpringDataAccountRepository;
import com.wheres.api.account.domain.Account;
import com.wheres.api.account.domain.model.Role;
import com.wheres.api.placeOwner.domain.entity.PlaceOwner;
import com.wheres.api.placeOwner.domain.repository.PlaceOwnerRepository;
import com.wheres.api.shared.exception.RecordNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

@Service
public class CreatePlaceOwnerUseCase {

    private final PlaceOwnerRepository placeOwnerRepository;
    private final SpringDataAccountRepository springDataAccountRepository;

    public CreatePlaceOwnerUseCase(PlaceOwnerRepository placeOwnerRepository, SpringDataAccountRepository springDataAccountRepository) {
        this.placeOwnerRepository = placeOwnerRepository;
        this.springDataAccountRepository = springDataAccountRepository;
    }

    @Transactional
    public PlaceOwner execute(Long accountId) {
        var account = springDataAccountRepository.findById(accountId)
                .orElseThrow(() -> new RecordNotFoundException(accountId));

        if (account.getRoles().contains(Role.ROLE_USER)) {
            account.getRoles().add(Role.ROLE_PLACE_OWNER);
            springDataAccountRepository.save(account);
        }

        var newPlaceOwner = PlaceOwner.builder()
                .accountId(account.getId())
                .build();

        return placeOwnerRepository.save(newPlaceOwner);
    }
}