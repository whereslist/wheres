package com.wheres.api.openingHour.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataOpeningHourRepository extends JpaRepository<OpeningHourEntity, Long> {

}
