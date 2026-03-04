package com.wheres.api.announcementDocument.domain.repository;

import com.wheres.api.announcement.domain.entity.Announcement;

import java.util.UUID;

public interface AnnouncementDocumentRepository {
    void save(Announcement announcement);
    void delete(UUID id);
}
