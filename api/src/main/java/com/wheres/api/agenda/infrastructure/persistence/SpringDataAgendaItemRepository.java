package com.wheres.api.agenda.infrastructure.persistence;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public interface SpringDataAgendaItemRepository extends JpaRepository<AgendaItemEntity, UUID> {

    List<AgendaItemEntity> findByAccountId(UUID accountId);

    List<AgendaItemEntity> findByAccountIdAndScheduledDateGreaterThanEqualOrderByScheduledDateAsc(
            UUID accountId, LocalDate from);

    List<AgendaItemEntity> findByAccountIdAndScheduledDateBeforeOrderByScheduledDateDesc(
            UUID accountId, LocalDate before);

    /** Feed: PLACE agenda items added by persons whose alias names are in the given set. */
    @Query("""
            SELECT a FROM AgendaItemEntity a
            WHERE a.accountId IN (
                SELECT p.accountEntity.id FROM PersonEntity p
                JOIN p.aliasEntity al
                WHERE al.aliasName IN :aliasNames
            )
            AND a.type = com.wheres.api.agenda.domain.model.AgendaItemType.PLACE
            ORDER BY a.createdAt DESC
            """)
    List<AgendaItemEntity> findByPersonAliasNames(@Param("aliasNames") Set<String> aliasNames, Pageable pageable);
}
