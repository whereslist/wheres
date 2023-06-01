package com.whereslist.api.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.whereslist.api.model.Address;

public interface AddressRepository extends JpaRepository<Address, Long> {

}
