package com.wheres.api.announcement.application.usecase;

import com.wheres.api.account.domain.gateway.AccountGateway;
import com.wheres.api.announcement.domain.entity.Announcement;
import com.wheres.api.announcement.domain.repository.AnnouncementRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class GetMyAnnouncementsUseCase {

    private final AnnouncementRepository announcementRepository;
    private final AccountGateway accountGateway;

    public GetMyAnnouncementsUseCase(AnnouncementRepository announcementRepository,
                                     AccountGateway accountGateway) {
        this.announcementRepository = announcementRepository;
        this.accountGateway = accountGateway;
    }

    public Page<Announcement> execute(int page, int size) {
        UUID accountId = accountGateway.getSessionAccount()
                .orElseThrow(() -> new IllegalStateException("User must be authenticated"))
                .getId();
        return announcementRepository.findByOwnerAccountId(accountId, PageRequest.of(page, size));
    }
}
