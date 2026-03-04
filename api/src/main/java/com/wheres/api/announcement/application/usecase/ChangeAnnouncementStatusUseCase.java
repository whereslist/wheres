package com.wheres.api.announcement.application.usecase;

import com.wheres.api.account.domain.gateway.AccountGateway;
import com.wheres.api.announcement.application.dto.ChangeAnnouncementStatusRequestDTO;
import com.wheres.api.announcement.domain.entity.Announcement;
import com.wheres.api.announcement.domain.event.AnnouncementSavedEvent;
import com.wheres.api.announcement.domain.repository.AnnouncementRepository;
import com.wheres.api.shared.exception.RecordNotFoundException;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class ChangeAnnouncementStatusUseCase {

    private final AnnouncementRepository announcementRepository;
    private final AccountGateway accountGateway;
    private final ApplicationEventPublisher eventPublisher;

    public ChangeAnnouncementStatusUseCase(AnnouncementRepository announcementRepository,
                                           AccountGateway accountGateway,
                                           ApplicationEventPublisher eventPublisher) {
        this.announcementRepository = announcementRepository;
        this.accountGateway = accountGateway;
        this.eventPublisher = eventPublisher;
    }

    public Announcement execute(String slug, ChangeAnnouncementStatusRequestDTO dto) {
        UUID accountId = accountGateway.getSessionAccount()
                .orElseThrow(() -> new IllegalStateException("User must be authenticated"))
                .getId();

        Announcement announcement = announcementRepository.findBySlug(slug)
                .orElseThrow(() -> new RecordNotFoundException(slug));

        if (!announcement.getOwnerAccountId().equals(accountId)) {
            throw new IllegalStateException("Not authorized to update this announcement");
        }

        announcement.setStatus(dto.status());
        Announcement saved = announcementRepository.save(announcement);
        eventPublisher.publishEvent(new AnnouncementSavedEvent(saved));
        return saved;
    }
}
