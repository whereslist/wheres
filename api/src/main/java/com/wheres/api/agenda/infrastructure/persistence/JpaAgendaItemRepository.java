package com.wheres.api.agenda.infrastructure.persistence;

import com.wheres.api.agenda.domain.entity.AgendaItem;
import com.wheres.api.agenda.domain.repository.AgendaItemRepository;
import com.wheres.api.agenda.infrastructure.mapper.AgendaItemMapper;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Repository
public class JpaAgendaItemRepository implements AgendaItemRepository {

    private final SpringDataAgendaItemRepository springDataAgendaItemRepository;
    private final AgendaItemMapper agendaItemMapper;

    public JpaAgendaItemRepository(
            SpringDataAgendaItemRepository springDataAgendaItemRepository,
            AgendaItemMapper agendaItemMapper) {
        this.springDataAgendaItemRepository = springDataAgendaItemRepository;
        this.agendaItemMapper = agendaItemMapper;
    }

    @Override
    public AgendaItem save(AgendaItem item) {
        AgendaItemEntity entity = agendaItemMapper.toEntity(item);
        AgendaItemEntity saved = springDataAgendaItemRepository.save(entity);
        return agendaItemMapper.toDomain(saved);
    }

    @Override
    public Optional<AgendaItem> findById(UUID id) {
        return springDataAgendaItemRepository.findById(id)
                .map(agendaItemMapper::toDomain);
    }

    @Override
    public List<AgendaItem> findByAccountId(UUID accountId) {
        return springDataAgendaItemRepository.findByAccountId(accountId)
                .stream()
                .map(agendaItemMapper::toDomain)
                .toList();
    }

    @Override
    public List<AgendaItem> findUpcomingByAccountId(UUID accountId, LocalDate from) {
        return springDataAgendaItemRepository
                .findByAccountIdAndScheduledDateGreaterThanEqualOrderByScheduledDateAsc(accountId, from)
                .stream()
                .map(agendaItemMapper::toDomain)
                .toList();
    }

    @Override
    public List<AgendaItem> findPastByAccountId(UUID accountId, LocalDate before) {
        return springDataAgendaItemRepository
                .findByAccountIdAndScheduledDateBeforeOrderByScheduledDateDesc(accountId, before)
                .stream()
                .map(agendaItemMapper::toDomain)
                .toList();
    }

    @Override
    public void delete(AgendaItem item) {
        AgendaItemEntity entity = agendaItemMapper.toEntity(item);
        springDataAgendaItemRepository.delete(entity);
    }

    @Override
    public List<AgendaItem> findByPersonAliasNames(Set<String> aliasNames, int limit) {
        if (aliasNames == null || aliasNames.isEmpty()) return List.of();
        return springDataAgendaItemRepository
                .findByPersonAliasNames(aliasNames, PageRequest.of(0, limit))
                .stream()
                .map(agendaItemMapper::toDomain)
                .toList();
    }
}
