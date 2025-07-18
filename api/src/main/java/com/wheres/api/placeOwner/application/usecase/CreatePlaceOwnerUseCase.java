package com.wheres.api.placeOwner.application.usecase;

import com.wheres.api.account.control.AccountRepository;
import com.wheres.api.account.entity.Account;
import com.wheres.api.account.entity.Role;
import com.wheres.api.placeOwner.domain.entity.PlaceOwner;
import com.wheres.api.placeOwner.domain.repository.PlaceOwnerRepository;
import com.wheres.api.shared.exception.RecordNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

@Service
public class CreatePlaceOwnerUseCase {

    private final PlaceOwnerRepository placeOwnerRepository;
    private final AccountRepository accountRepository;

    public CreatePlaceOwnerUseCase(PlaceOwnerRepository placeOwnerRepository, AccountRepository accountRepository) {
        this.placeOwnerRepository = placeOwnerRepository;
        this.accountRepository = accountRepository;
    }

    @Transactional
    public PlaceOwner execute(Long accountId) {
        var account = accountRepository.findById(accountId)
                .orElseThrow(() -> new RecordNotFoundException(accountId));

        if (account.getRoles().contains(Role.ROLE_USER)) {
            account.getRoles().add(Role.ROLE_PLACE_OWNER);
            accountRepository.save(account);
        }

        var newPlaceOwner = PlaceOwner.builder()
                .accountId(account.getId())
                .build();

        return placeOwnerRepository.save(newPlaceOwner);
    }
}