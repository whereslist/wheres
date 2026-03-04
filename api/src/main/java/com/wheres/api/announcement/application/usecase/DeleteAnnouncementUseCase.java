package com.wheres.api.announcement.application.usecase;

import com.wheres.api.account.domain.gateway.AccountGateway;
import com.wheres.api.announcement.domain.entity.Announcement;
import com.wheres.api.announcement.domain.repository.AnnouncementRepository;
import com.wheres.api.announcementDocument.domain.repository.AnnouncementDocumentRepository;
import com.wheres.api.shared.exception.RecordNotFoundException;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class DeleteAnnouncementUseCase {

    private final AnnouncementRepository announcementRepository;
    private final AccountGateway accountGateway;
    private final AnnouncementDocumentRepository announcementDocumentRepository;

    public DeleteAnnouncementUseCase(AnnouncementRepository announcementRepository,
                                     AccountGateway accountGateway,
                                     AnnouncementDocumentRepository announcementDocumentRepository) {
        this.announcementRepository = announcementRepository;
        this.accountGateway = accountGateway;
        this.announcementDocumentRepository = announcementDocumentRepository;
    }

    public void execute(String slug) {
        UUID accountId = accountGateway.getSessionAccount()
                .orElseThrow(() -> new IllegalStateException("User must be authenticated"))
                .getId();

        Announcement announcement = announcementRepository.findBySlug(slug)
                .orElseThrow(() -> new RecordNotFoundException(slug));

        if (!announcement.getOwnerAccountId().equals(accountId)) {
            throw new IllegalStateException("Not authorized to delete this announcement");
        }

        announcementDocumentRepository.delete(announcement.getId());
        announcementRepository.delete(announcement);
    }
}
