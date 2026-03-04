package com.wheres.api.announcement.application.usecase;

import com.wheres.api.account.domain.gateway.AccountGateway;
import com.wheres.api.announcement.domain.entity.Announcement;
import com.wheres.api.announcement.domain.event.AnnouncementSavedEvent;
import com.wheres.api.announcement.domain.repository.AnnouncementRepository;
import com.wheres.api.shared.exception.AccessForbiddenException;
import com.wheres.api.shared.exception.RecordNotFoundException;
import com.wheres.api.upload.application.dto.FileInput;
import com.wheres.api.upload.application.dto.UploadContext;
import com.wheres.api.upload.domain.gateway.StorageGateway;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class UploadAnnouncementPhotoUseCase {

    private final AnnouncementRepository announcementRepository;
    private final AccountGateway accountGateway;
    private final StorageGateway storageGateway;
    private final ApplicationEventPublisher eventPublisher;

    public UploadAnnouncementPhotoUseCase(
            AnnouncementRepository announcementRepository,
            AccountGateway accountGateway,
            StorageGateway storageGateway,
            ApplicationEventPublisher eventPublisher) {
        this.announcementRepository = announcementRepository;
        this.accountGateway = accountGateway;
        this.storageGateway = storageGateway;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public Announcement execute(String slug, FileInput fileInput) {
        if (fileInput == null || fileInput.content() == null || !fileInput.contentType().startsWith("image/")) {
            throw new IllegalArgumentException("Only image files are allowed.");
        }

        UUID accountId = accountGateway.getSessionAccount()
                .orElseThrow(() -> new IllegalStateException("User must be authenticated"))
                .getId();

        Announcement announcement = announcementRepository.findBySlug(slug)
                .orElseThrow(() -> new RecordNotFoundException(slug));

        if (!announcement.getOwnerAccountId().equals(accountId)) {
            throw new AccessForbiddenException();
        }

        var context = new UploadContext("announcements", announcement.getId().toString(), "photos");
        String photoUrl = storageGateway.uploadFile(fileInput, context);

        List<String> updatedUrls = new ArrayList<>(announcement.getPhotoUrls());
        updatedUrls.add(photoUrl);
        announcement.setPhotoUrls(updatedUrls);

        Announcement saved = announcementRepository.save(announcement);
        eventPublisher.publishEvent(new AnnouncementSavedEvent(saved));
        return saved;
    }
}
