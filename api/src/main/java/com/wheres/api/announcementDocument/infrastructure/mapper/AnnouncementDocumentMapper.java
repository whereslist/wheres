package com.wheres.api.announcementDocument.infrastructure.mapper;

import com.wheres.api.address.domain.entity.Address;
import com.wheres.api.announcement.domain.entity.Announcement;
import com.wheres.api.announcementDocument.domain.entity.AnnouncementDocument;
import org.springframework.stereotype.Component;

@Component
public class AnnouncementDocumentMapper {

    public AnnouncementDocument toDocument(Announcement announcement) {
        String photoUrl = announcement.getPhotoUrls() != null && !announcement.getPhotoUrls().isEmpty()
                ? announcement.getPhotoUrls().get(0) : null;

        Double latitude = null;
        Double longitude = null;
        Address eff = announcement.getEffectiveAddress();
        if (eff != null) {
            if (eff.getLatitude() != null) latitude = eff.getLatitude().doubleValue();
            if (eff.getLongitude() != null) longitude = eff.getLongitude().doubleValue();
        }

        return new AnnouncementDocument(
                announcement.getId(),
                announcement.getSlug(),
                announcement.getOwnerAliasName(),
                announcement.getTitle(),
                announcement.getDescription(),
                photoUrl,
                announcement.getAnnouncementType() != null ? announcement.getAnnouncementType().name() : null,
                announcement.getStatus() != null ? announcement.getStatus().name() : null,
                announcement.getAddressFormatted(),
                latitude,
                longitude
        );
    }
}
