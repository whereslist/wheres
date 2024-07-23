package com.whereslist.api.district;

import com.whereslist.api.city.City;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DistrictRepository extends JpaRepository<District, Long>{
	@Query("SELECT d FROM District d WHERE d.city = :city")
	List<District> findByCity(City city);
}
