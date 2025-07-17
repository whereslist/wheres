package com.whereslist.api.address.infrastructure.rest;

import com.whereslist.api.address.application.dto.AddressRequestDTO;
import com.whereslist.api.address.application.usecase.CreateAddressUseCase;
import com.whereslist.api.address.application.usecase.FindAddressByIdUseCase;
import com.whereslist.api.address.domain.entity.Address;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class AddressController {
    private final CreateAddressUseCase createAddressUseCase;
    private final FindAddressByIdUseCase findAddressByIdUseCase;

    public AddressController(CreateAddressUseCase createAddressUseCase,
                             FindAddressByIdUseCase findAddressByIdUseCase) {
        this.createAddressUseCase = createAddressUseCase;
        this.findAddressByIdUseCase = findAddressByIdUseCase;
    }

    @PostMapping("/auth/addresses")
    public ResponseEntity<Void> create(@RequestBody AddressRequestDTO dto) {
        createAddressUseCase.execute(dto);
        return ResponseEntity.status(201).build();
    }

    @GetMapping("/public/addresses/{addressId}")
    public ResponseEntity<Address> findById(@PathVariable Long addressId) {
        return findAddressByIdUseCase.execute(addressId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }


}