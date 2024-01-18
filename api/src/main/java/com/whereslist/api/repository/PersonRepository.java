package com.whereslist.api.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.whereslist.api.model.Person;

public interface PersonRepository extends JpaRepository<Person, Long>{

}
