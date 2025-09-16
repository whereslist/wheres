package com.wheres.api.neighborhood.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataNeighborhoodRepository extends JpaRepository<NeighborhoodEntity, Long> {

}
