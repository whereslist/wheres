package com.whereslist.api.address.boundary;

import com.whereslist.api.address.entity.Address;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface AddressService {

    Page<Address> listPageable(Pageable pageable);

    Optional<Address> findById(Long addressId);

    Address create(AddressRequestDTO addressRequestDTO);

    void delete(Long addressId);
}
