package com.whereslist.api.openingHour.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SpringDataOpeningHourRepository extends JpaRepository<OpeningHourEntity, Long> {

}
