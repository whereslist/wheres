package com.whereslist.api.address.boundary;

import com.whereslist.api.address.entity.Address;
import com.whereslist.api.shared.exception.RecordNotFoundException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.NonNull;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class AddressController {

    private final AddressService addressService;

    public AddressController(AddressService addressService) {
        this.addressService = addressService;
    }

    @GetMapping("/public/addresses/{addressId}")
    public ResponseEntity<Address> findById(@PathVariable @NotNull @Positive @NonNull Long addressId) {
        Address address = addressService.findById(addressId).orElseThrow(() -> new RecordNotFoundException(addressId));
        return ResponseEntity.ok(address);
    }

    /*
        @GetMapping("/public/addresses/by-district/{districtId}")
        public @ResponseBody List<Address> listByDistrict(@PathVariable @NotNull @Positive @NonNull Long districtId) {
            return addressService.listByDistrict(districtId);
        }
    */

    @PostMapping("/auth/addresses")
    public ResponseEntity<Void> create(@RequestBody @Valid AddressRequestDTO addressRequestDTO) {
        addressService.create(addressRequestDTO);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    /*
        @PutMapping("/auth/addresses/{addressId}")
        public ResponseEntity<Address> update(@PathVariable @NotNull @Positive Long countryId,
                @PathVariable @NotNull @Positive Long stateId, @PathVariable @NotNull @Positive @NonNull Long cityId,
                @PathVariable @NotNull @Positive @NonNull Long addressId, @RequestBody @Valid Address address) {
            Optional<Address> updatedAddress = addressService.update(addressId, address, cityId);
            return updatedAddress.map(recordUpdated -> ResponseEntity.ok().body(recordUpdated))
                    .orElse(ResponseEntity.notFound().build());
        }
    */

    @DeleteMapping("/private/addresses/{addressId}")
    public void delete(@PathVariable @NotNull @Positive @NonNull Long addressId) {
        addressService.delete(addressId);
    }

}