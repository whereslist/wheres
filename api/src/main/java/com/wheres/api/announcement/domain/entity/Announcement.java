package com.wheres.api.announcement.domain.entity;

import com.wheres.api.address.domain.entity.Address;
import com.wheres.api.alias.domain.entity.Alias;
import com.wheres.api.alias.domain.model.AliasType;
import com.wheres.api.announcement.domain.model.AnnouncementStatus;
import com.wheres.api.announcement.domain.model.AnnouncementType;
import com.wheres.api.place.domain.entity.Place;
import com.wheres.api.shared.feature.domain.entity.ContactInfo;
import lombok.*;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@Builder
@EqualsAndHashCode(of = "id")
@ToString(of = {"id", "slug", "ownerAlias"})
public class Announcement {

    private UUID id;
    private String slug;
    private UUID ownerAccountId;
    private Alias ownerAlias;

    private String title;
    private String description;

    private AnnouncementType announcementType;
    private AnnouncementStatus status;

    private Place place;
    private Address address;

    private ContactInfo contactInfo;

    private boolean showAuthor;
    private boolean listedOnProfile;

    private List<String> photoUrls;

    private Instant expiresAt;
    private Instant createdAt;
    private Instant updatedAt;
    private long viewCount;

    private LocalDate neededFrom;
    private LocalDate neededUntil;

    public Announcement(
            UUID id,
            String slug,
            UUID ownerAccountId,
            Alias ownerAlias,
            String title,
            String description,
            AnnouncementType announcementType,
            AnnouncementStatus status,
            Place place,
            Address address,
            ContactInfo contactInfo,
            boolean showAuthor,
            boolean listedOnProfile,
            List<String> photoUrls,
            Instant expiresAt,
            Instant createdAt,
            Instant updatedAt,
            long viewCount,
            LocalDate neededFrom,
            LocalDate neededUntil) {

        if (ownerAccountId == null) throw new IllegalArgumentException("ownerAccountId cannot be null");
        if (ownerAlias == null) throw new IllegalArgumentException("ownerAlias cannot be null");
        if (title == null || title.isBlank()) throw new IllegalArgumentException("title cannot be blank");

        this.id = id;
        this.slug = slug;
        this.ownerAccountId = ownerAccountId;
        this.ownerAlias = ownerAlias;
        this.title = title;
        this.description = description;
        this.announcementType = announcementType != null ? announcementType : AnnouncementType.NEIGHBORHOOD;
        this.status = status != null ? status : AnnouncementStatus.ACTIVE;
        this.place = place;
        this.address = address;
        this.contactInfo = contactInfo != null ? contactInfo : new ContactInfo();
        this.showAuthor = showAuthor;
        this.listedOnProfile = listedOnProfile;
        this.photoUrls = photoUrls != null ? photoUrls : List.of();
        this.expiresAt = expiresAt != null ? expiresAt : Instant.now().plus(java.time.Duration.ofDays(30));
        this.createdAt = createdAt != null ? createdAt : Instant.now();
        this.updatedAt = updatedAt != null ? updatedAt : this.createdAt;
        this.viewCount = viewCount;
        this.neededFrom = neededFrom;
        this.neededUntil = neededUntil;
    }

    public String getOwnerAliasName() {
        return ownerAlias != null ? ownerAlias.getAliasName() : null;
    }

    public AliasType getOwnerAliasType() {
        return ownerAlias != null ? ownerAlias.getAliasType() : null;
    }

    public String getPlaceName() {
        return place != null ? place.getName() : null;
    }

    public String getPlaceAliasName() {
        return place != null ? place.getAliasName() : null;
    }

    public String getAddressFormatted() {
        if (place != null) {
            Address eff = place.getEffectiveAddress();
            if (eff != null) return eff.getDisplayAddressOrFallback();
        }
        return address != null ? address.getDisplayAddressOrFallback() : null;
    }

    public Address getEffectiveAddress() {
        if (place != null) {
            Address eff = place.getEffectiveAddress();
            if (eff != null) return eff;
        }
        return address;
    }

    public boolean isExpired() {
        return expiresAt != null && Instant.now().isAfter(expiresAt);
    }

    public void incrementViewCount() {
        this.viewCount++;
    }
}
