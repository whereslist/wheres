package com.wheres.api.announcement.domain.event;

import com.wheres.api.announcement.domain.entity.Announcement;

public record AnnouncementSavedEvent(Announcement announcement) {
}
