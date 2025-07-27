package com.wheres.api.address.domain.repository;

import com.wheres.api.address.domain.entity.Address;

import java.util.Optional;

public interface AddressRepository {

    Optional<Address> findById(Long addressId);

    Address save(Address address);

}
