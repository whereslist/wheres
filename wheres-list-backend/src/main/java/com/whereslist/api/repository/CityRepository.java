package com.whereslist.api.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.whereslist.api.model.City;
import com.whereslist.api.model.State;

public interface CityRepository extends JpaRepository<City, Long> {
	List<City> findByState(State state);
}
