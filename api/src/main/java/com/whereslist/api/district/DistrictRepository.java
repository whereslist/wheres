package com.whereslist.api.district;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.whereslist.api.city.City;

public interface DistrictRepository extends JpaRepository<District, Long>{
	@Query("SELECT d FROM District d WHERE d.city = :city")
	List<District> findByCity(City city);
}
