package com.whereslist.api.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.whereslist.api.model.Section;

public interface SectionRepository extends JpaRepository<Section, Long> {

}
