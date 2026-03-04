package com.wheres.api.announcement.application.usecase;

import com.wheres.api.announcement.domain.entity.Announcement;
import com.wheres.api.announcement.domain.event.AnnouncementSavedEvent;
import com.wheres.api.announcement.domain.repository.AnnouncementRepository;
import com.wheres.api.shared.exception.RecordNotFoundException;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

@Service
public class IncrementAnnouncementViewUseCase {

    private final AnnouncementRepository announcementRepository;
    private final ApplicationEventPublisher eventPublisher;

    public IncrementAnnouncementViewUseCase(AnnouncementRepository announcementRepository,
                                            ApplicationEventPublisher eventPublisher) {
        this.announcementRepository = announcementRepository;
        this.eventPublisher = eventPublisher;
    }

    public void execute(String slug) {
        Announcement announcement = announcementRepository.findBySlug(slug)
                .orElseThrow(() -> new RecordNotFoundException(slug));
        announcement.incrementViewCount();
        announcementRepository.save(announcement);
    }
}
