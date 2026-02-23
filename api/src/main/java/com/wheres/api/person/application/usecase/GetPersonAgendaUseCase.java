package com.wheres.api.person.application.usecase;

import com.wheres.api.agenda.domain.entity.AgendaItem;
import com.wheres.api.agenda.domain.repository.AgendaItemRepository;
import com.wheres.api.event.domain.entity.Event;
import com.wheres.api.event.domain.repository.EventRepository;
import com.wheres.api.person.domain.entity.Person;
import com.wheres.api.person.domain.repository.PersonRepository;
import com.wheres.api.shared.exception.RecordNotFoundException;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Builds the full agenda for a person: confirmed event participations + custom agenda items.
 *
 * <p>Confirmed events come from the {@code event_participants} table — the person explicitly
 * clicked "Confirmar Presença". Custom items are platform-place visits and external entries
 * added manually by the person.</p>
 */
@Service
public class GetPersonAgendaUseCase {

    private final PersonRepository personRepository;
    private final EventRepository eventRepository;
    private final AgendaItemRepository agendaItemRepository;

    public GetPersonAgendaUseCase(
            PersonRepository personRepository,
            EventRepository eventRepository,
            AgendaItemRepository agendaItemRepository) {
        this.personRepository = personRepository;
        this.eventRepository = eventRepository;
        this.agendaItemRepository = agendaItemRepository;
    }

    public record AgendaResult(List<Event> confirmedEvents, List<AgendaItem> customItems) {}

    public AgendaResult execute(String aliasName, boolean past, LocalDate referenceDate) {
        Person person = personRepository.findByAliasName(aliasName)
                .orElseThrow(() -> new RecordNotFoundException(aliasName));

        LocalDateTime todayStart = referenceDate.atStartOfDay();

        if (past) {
            return new AgendaResult(
                    eventRepository.findPastByParticipantAccountId(person.getAccountId(), todayStart),
                    agendaItemRepository.findPastByAccountId(person.getAccountId(), referenceDate)
            );
        }

        return new AgendaResult(
                eventRepository.findUpcomingByParticipantAccountId(person.getAccountId(), todayStart),
                agendaItemRepository.findUpcomingByAccountId(person.getAccountId(), referenceDate)
        );
    }
}
