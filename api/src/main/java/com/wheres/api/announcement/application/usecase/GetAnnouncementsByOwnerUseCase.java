package com.wheres.api.announcement.application.usecase;

import com.wheres.api.announcement.domain.entity.Announcement;
import com.wheres.api.announcement.domain.repository.AnnouncementRepository;
import com.wheres.api.community.application.service.CommunityAccessService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

@Service
public class GetAnnouncementsByOwnerUseCase {

    private final AnnouncementRepository announcementRepository;
    private final CommunityAccessService communityAccessService;

    public GetAnnouncementsByOwnerUseCase(
            AnnouncementRepository announcementRepository,
            CommunityAccessService communityAccessService) {
        this.announcementRepository = announcementRepository;
        this.communityAccessService = communityAccessService;
    }

    public Page<Announcement> execute(String ownerAliasName, int page, int size) {
        communityAccessService.assertCanViewContent(ownerAliasName);
        return announcementRepository.findListedByOwnerAliasName(ownerAliasName, PageRequest.of(page, size));
    }
}
