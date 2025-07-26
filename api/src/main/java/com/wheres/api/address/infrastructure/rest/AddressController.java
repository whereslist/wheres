package com.wheres.api.address.infrastructure.rest;

import com.wheres.api.address.application.dto.AddressRequestDTO;
import com.wheres.api.address.application.usecase.FindOrCreateAddressUseCase;
import com.wheres.api.address.application.usecase.FindAddressByIdUseCase;
import com.wheres.api.address.domain.entity.Address;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class AddressController {
    private final FindOrCreateAddressUseCase findOrCreateAddressUseCase;
    private final FindAddressByIdUseCase findAddressByIdUseCase;

    public AddressController(FindOrCreateAddressUseCase findOrCreateAddressUseCase,
                             FindAddressByIdUseCase findAddressByIdUseCase) {
        this.findOrCreateAddressUseCase = findOrCreateAddressUseCase;
        this.findAddressByIdUseCase = findAddressByIdUseCase;
    }

    @PostMapping("/auth/addresses")
    public ResponseEntity<Void> create(@RequestBody AddressRequestDTO dto) {
        findOrCreateAddressUseCase.execute(dto);
        return ResponseEntity.status(201).build();
    }

    @GetMapping("/public/addresses/{addressId}")
    public ResponseEntity<Address> findById(@PathVariable Long addressId) {
        return findAddressByIdUseCase.execute(addressId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }


}