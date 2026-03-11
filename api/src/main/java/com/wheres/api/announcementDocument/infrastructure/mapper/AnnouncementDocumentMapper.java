package com.wheres.api.announcementDocument.infrastructure.mapper;

import com.wheres.api.address.domain.entity.Address;
import com.wheres.api.announcement.domain.entity.Announcement;
import com.wheres.api.announcementDocument.domain.entity.AnnouncementDocument;
import org.springframework.stereotype.Component;
import org.springframework.data.elasticsearch.core.geo.GeoPoint;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

@Component
public class AnnouncementDocumentMapper {

    public AnnouncementDocument toDocument(Announcement announcement) {
        String photoUrl = announcement.getPhotoUrls() != null && !announcement.getPhotoUrls().isEmpty()
                ? announcement.getPhotoUrls().get(0) : null;

        Double latitude = null;
        Double longitude = null;
        GeoPoint location = null;
        Address eff = announcement.getEffectiveAddress();
        if (eff != null) {
            if (eff.getLatitude() != null) latitude = eff.getLatitude().doubleValue();
            if (eff.getLongitude() != null) longitude = eff.getLongitude().doubleValue();
            if (eff.getLatitude() != null && eff.getLongitude() != null) {
                location = new GeoPoint(eff.getLatitude().doubleValue(), eff.getLongitude().doubleValue());
            }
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
                longitude,
                formatInstant(announcement.getExpiresAt()),
                formatInstant(announcement.getCreatedAt()),
                location
        );
    }

    private String formatInstant(Instant instant) {
        if (instant == null) return null;
        return LocalDateTime.ofInstant(instant, ZoneOffset.UTC)
                .format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
    }
}
