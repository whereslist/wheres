package com.wheres.api.agenda.application.usecase;

import com.wheres.api.account.domain.gateway.AccountGateway;
import com.wheres.api.agenda.application.dto.CreateAgendaItemRequestDTO;
import com.wheres.api.agenda.domain.entity.AgendaItem;
import com.wheres.api.agenda.domain.model.AgendaItemType;
import com.wheres.api.agenda.domain.repository.AgendaItemRepository;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class AddAgendaItemUseCase {

    private final AgendaItemRepository agendaItemRepository;
    private final AccountGateway accountGateway;

    public AddAgendaItemUseCase(AgendaItemRepository agendaItemRepository, AccountGateway accountGateway) {
        this.agendaItemRepository = agendaItemRepository;
        this.accountGateway = accountGateway;
    }

    public AgendaItem execute(CreateAgendaItemRequestDTO dto) {
        UUID accountId = accountGateway.getSessionAccount()
                .orElseThrow(() -> new IllegalStateException("User must be authenticated"))
                .getId();

        validateTypeFields(dto);

        AgendaItem item = new AgendaItem(
                null,
                accountId,
                dto.type(),
                dto.placeAliasName(),
                dto.title(),
                dto.scheduledDate(),
                dto.scheduledStartTime(),
                dto.scheduledEndTime(),
                dto.locationName(),
                dto.notes(),
                null
        );

        return agendaItemRepository.save(item);
    }

    private void validateTypeFields(CreateAgendaItemRequestDTO dto) {
        if (dto.type() == AgendaItemType.PLATFORM_PLACE && (dto.placeAliasName() == null || dto.placeAliasName().isBlank())) {
            throw new IllegalArgumentException("placeAliasName is required for PLATFORM_PLACE items");
        }
        if (dto.type() == AgendaItemType.EXTERNAL && (dto.title() == null || dto.title().isBlank())) {
            throw new IllegalArgumentException("title is required for EXTERNAL items");
        }
    }
}
