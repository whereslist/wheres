package com.whereslist.api.addressLine.boundary;

import com.whereslist.api.addressLine.AddressLineService;
import com.whereslist.api.addressLine.entity.AddressLine;
import com.whereslist.api.postalCode.boundary.PostalCodeRequestDTO;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;

@RestController
@RequestMapping("/api")
public class AddressLineController {
    private final AddressLineService addressLineService;

    public AddressLineController(AddressLineService addressLineService) {
        this.addressLineService = addressLineService;
    }

    @PostMapping("/public/address-lines/by-postal-code-and-country")
    ResponseEntity<AddressLine> findByPostalCodeAndCountryId(@RequestBody PostalCodeRequestDTO postalCodeRequestDTO) {
        Optional<AddressLine> addressLineOptional = addressLineService
                .findByPostalCodeAndCountryId(postalCodeRequestDTO);
        return addressLineOptional.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

}
