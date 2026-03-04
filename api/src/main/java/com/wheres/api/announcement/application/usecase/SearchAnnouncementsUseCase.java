package com.wheres.api.announcement.application.usecase;

import com.wheres.api.announcement.domain.entity.Announcement;
import com.wheres.api.announcement.domain.repository.AnnouncementRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

@Service
public class SearchAnnouncementsUseCase {

    private final AnnouncementRepository announcementRepository;

    public SearchAnnouncementsUseCase(AnnouncementRepository announcementRepository) {
        this.announcementRepository = announcementRepository;
    }

    public Page<Announcement> execute(String query, int page, int size) {
        if (query == null || query.isBlank()) {
            return announcementRepository.findAllActive(PageRequest.of(page, size));
        }
        return announcementRepository.findAllActiveByQuery(query, PageRequest.of(page, size));
    }
}
