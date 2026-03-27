package com.wheres.api.announcement.infrastructure.persistence;

import com.wheres.api.address.infrastructure.persistence.AddressEntity;
import com.wheres.api.alias.infrastructure.persistence.AliasEntity;
import com.wheres.api.announcement.domain.model.AnnouncementStatus;
import com.wheres.api.announcement.domain.model.AnnouncementType;
import com.wheres.api.place.infrastructure.persistence.PlaceEntity;
import com.wheres.api.shared.feature.infrastructure.persistence.ContactInfoEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "announcements", indexes = {
        @Index(name = "idx_announcements_slug", columnList = "slug"),
        @Index(name = "idx_announcements_owner_account", columnList = "owner_account_id"),
        @Index(name = "idx_announcements_owner_alias", columnList = "owner_alias_id"),
        @Index(name = "idx_announcements_active_listing", columnList = "listed_on_profile, status, created_at"),
        @Index(name = "idx_announcements_type", columnList = "announcement_type")
})
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = "id")
public class AnnouncementEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true, length = 300)
    private String slug;

    @Column(name = "owner_account_id", nullable = false)
    private UUID ownerAccountId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_alias_id", nullable = false)
    private AliasEntity ownerAlias;

    @Column(nullable = false, length = 100)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "announcement_type", nullable = false, length = 20)
    private AnnouncementType announcementType = AnnouncementType.NEIGHBORHOOD;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private AnnouncementStatus status = AnnouncementStatus.ACTIVE;

    @JoinColumn(name = "place_id")
    @ManyToOne(fetch = FetchType.LAZY)
    private PlaceEntity placeEntity;

    @JoinColumn(name = "address_id")
    @ManyToOne(fetch = FetchType.LAZY)
    private AddressEntity addressEntity;

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JoinColumn(name = "contact_info_id")
    private ContactInfoEntity contactInfo;

    @Column(name = "show_author", nullable = false)
    private boolean showAuthor;

    @Column(name = "listed_on_profile", nullable = false)
    private boolean listedOnProfile;

    @OneToMany(mappedBy = "announcement", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("displayOrder ASC")
    private List<AnnouncementPhotoEntity> photos = new ArrayList<>();

    @Column(name = "expires_at")
    private Instant expiresAt;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Column(name = "view_count", nullable = false)
    private long viewCount = 0;

    @Column(name = "needed_from")
    private LocalDate neededFrom;

    @Column(name = "needed_until")
    private LocalDate neededUntil;
}
