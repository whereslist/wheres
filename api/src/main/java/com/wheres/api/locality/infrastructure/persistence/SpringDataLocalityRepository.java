package com.wheres.api.locality.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataLocalityRepository extends JpaRepository<LocalityEntity, Long> {

}
