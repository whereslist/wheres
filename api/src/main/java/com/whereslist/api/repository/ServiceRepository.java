package com.whereslist.api.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.whereslist.api.model.Service;

public interface ServiceRepository extends JpaRepository<Service, Long> {

}
