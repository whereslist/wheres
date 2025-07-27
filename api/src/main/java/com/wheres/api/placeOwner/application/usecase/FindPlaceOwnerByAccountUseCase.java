package com.wheres.api.placeOwner.application.usecase;

import com.wheres.api.account.domain.entity.Account;
import com.wheres.api.placeOwner.domain.entity.PlaceOwner;
import com.wheres.api.placeOwner.domain.repository.PlaceOwnerRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class FindPlaceOwnerByAccountUseCase {

    private final PlaceOwnerRepository placeOwnerRepository;

    public FindPlaceOwnerByAccountUseCase(PlaceOwnerRepository placeOwnerRepository) {
        this.placeOwnerRepository = placeOwnerRepository;
    }

    /**
     * Encontra um PlaceOwner associado a uma conta.
     *
     * @param account A conta do usuário.
     * @return um Optional contendo o PlaceOwner se ele existir.
     */
    public Optional<PlaceOwner> execute(Account account) {
        return placeOwnerRepository.findByAccountId(account.getId());
    }
}