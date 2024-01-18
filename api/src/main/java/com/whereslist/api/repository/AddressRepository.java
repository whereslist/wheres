package com.whereslist.api.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.whereslist.api.model.Address;
import com.whereslist.api.model.City;

public interface AddressRepository extends JpaRepository<Address, Long> {
	List<Address> findByCity(City city);
}
