package com.whereslist.api.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.whereslist.api.model.City;

public interface CityRepository extends JpaRepository<City, Long> {

}
