package com.whereslist.api.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.whereslist.api.model.OpeningHour;

public interface OpeningHourRepository extends JpaRepository<OpeningHour, Long> {

}
