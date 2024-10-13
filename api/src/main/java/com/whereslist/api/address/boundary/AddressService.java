package com.whereslist.api.address.boundary;

import com.whereslist.api.address.entity.Address;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.lang.NonNull;

import java.util.Optional;

public interface AddressService {

    Page<Address> listPageable(@NonNull Pageable pageable);

    Optional<Address> findById(@NonNull Long addressId);

    Address create(AddressRequestDTO addressRequestDTO);

    void delete(@NonNull Long addressId);
}
