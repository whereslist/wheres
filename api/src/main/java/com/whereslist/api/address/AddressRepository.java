package com.whereslist.api.address;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.whereslist.api.district.District;

@Repository
public interface AddressRepository extends JpaRepository<Address, Long> {
	List<Address> findByDistrict(District district);
}
