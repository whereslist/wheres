package com.whereslist.api.address.domain.repository;

import com.whereslist.api.address.domain.entity.Address;

import java.util.Optional;

public interface AddressRepository {

    Optional<Address> findById(Long addressId);

    Address save(Address address);

}
