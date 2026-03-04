package com.wheres.api.announcement.application.usecase;

import com.wheres.api.announcement.domain.entity.Announcement;
import com.wheres.api.announcement.domain.repository.AnnouncementRepository;
import com.wheres.api.shared.exception.RecordNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class GetAnnouncementBySlugUseCase {

    private final AnnouncementRepository announcementRepository;

    public GetAnnouncementBySlugUseCase(AnnouncementRepository announcementRepository) {
        this.announcementRepository = announcementRepository;
    }

    public Announcement execute(String slug) {
        return announcementRepository.findBySlug(slug)
                .orElseThrow(() -> new RecordNotFoundException(slug));
    }
}
