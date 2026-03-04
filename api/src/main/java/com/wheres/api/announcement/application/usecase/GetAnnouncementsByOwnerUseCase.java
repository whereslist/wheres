package com.wheres.api.announcement.application.usecase;

import com.wheres.api.announcement.domain.entity.Announcement;
import com.wheres.api.announcement.domain.repository.AnnouncementRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

@Service
public class GetAnnouncementsByOwnerUseCase {

    private final AnnouncementRepository announcementRepository;

    public GetAnnouncementsByOwnerUseCase(AnnouncementRepository announcementRepository) {
        this.announcementRepository = announcementRepository;
    }

    public Page<Announcement> execute(String ownerAliasName, int page, int size) {
        return announcementRepository.findListedByOwnerAliasName(ownerAliasName, PageRequest.of(page, size));
    }
}
