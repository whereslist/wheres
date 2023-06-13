package com.whereslist.api.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.whereslist.api.model.Division;

public interface DivisionRepository extends JpaRepository<Division, Long> {

}
