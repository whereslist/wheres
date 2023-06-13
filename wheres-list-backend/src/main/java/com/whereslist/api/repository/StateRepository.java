package com.whereslist.api.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.whereslist.api.model.State;

public interface StateRepository extends JpaRepository<State, Long> {

}
