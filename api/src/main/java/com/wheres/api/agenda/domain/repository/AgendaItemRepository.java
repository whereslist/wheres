package com.wheres.api.agenda.domain.repository;

import com.wheres.api.agenda.domain.entity.AgendaItem;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public interface AgendaItemRepository {

    AgendaItem save(AgendaItem item);

    Optional<AgendaItem> findById(UUID id);

    List<AgendaItem> findByAccountId(UUID accountId);

    /** Returns items with scheduledDate >= from, sorted ASC. */
    List<AgendaItem> findUpcomingByAccountId(UUID accountId, LocalDate from);

    /** Returns items with scheduledDate < before, sorted DESC (most recent first). */
    List<AgendaItem> findPastByAccountId(UUID accountId, LocalDate before);

    void delete(AgendaItem item);

    /** Feed: PLATFORM_PLACE agenda items added by persons whose alias names are in the given set. */
    List<AgendaItem> findByPersonAliasNames(Set<String> aliasNames, int limit);
}
