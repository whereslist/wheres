package com.wheres.api.agenda.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface SpringDataAgendaItemRepository extends JpaRepository<AgendaItemEntity, UUID> {

    List<AgendaItemEntity> findByAccountId(UUID accountId);

    List<AgendaItemEntity> findByAccountIdAndScheduledDateGreaterThanEqualOrderByScheduledDateAsc(
            UUID accountId, LocalDate from);

    List<AgendaItemEntity> findByAccountIdAndScheduledDateBeforeOrderByScheduledDateDesc(
            UUID accountId, LocalDate before);
}
