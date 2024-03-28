package com.whereslist.api.address;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.whereslist.api.city.City;

public interface AddressRepository extends JpaRepository<Address, Long> {
	List<Address> findByCity(City city);
}
