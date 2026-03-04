package com.wheres.api.announcementDocument.application.usecase;

import com.wheres.api.announcement.domain.entity.Announcement;
import com.wheres.api.announcementDocument.domain.repository.AnnouncementDocumentRepository;
import org.springframework.stereotype.Service;

@Service
public class IndexAnnouncementUseCase {

    private final AnnouncementDocumentRepository announcementDocumentRepository;

    public IndexAnnouncementUseCase(AnnouncementDocumentRepository announcementDocumentRepository) {
        this.announcementDocumentRepository = announcementDocumentRepository;
    }

    public void execute(Announcement announcement) {
        announcementDocumentRepository.save(announcement);
    }
}
