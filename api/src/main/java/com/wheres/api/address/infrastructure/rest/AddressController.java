package com.wheres.api.address.infrastructure.rest;

import com.wheres.api.address.application.usecase.FindAddressByIdUseCase;
import com.wheres.api.address.domain.entity.Address;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class AddressController {
    private final FindAddressByIdUseCase findAddressByIdUseCase;

    public AddressController(FindAddressByIdUseCase findAddressByIdUseCase) {
        this.findAddressByIdUseCase = findAddressByIdUseCase;
    }

    @GetMapping("/public/addresses/{addressId}")
    public ResponseEntity<Address> findById(@PathVariable Long addressId) {
        return findAddressByIdUseCase.execute(addressId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

}