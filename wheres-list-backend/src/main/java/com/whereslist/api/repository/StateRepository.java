package com.whereslist.api.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.whereslist.api.model.Country;
import com.whereslist.api.model.State;

public interface StateRepository extends JpaRepository<State, Long> {
	List<State> findByCountry(Country country);
}
