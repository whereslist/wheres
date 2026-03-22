package com.wheres.api.activity.infrastructure.persistence;

import com.wheres.api.activity.domain.model.ActivitySource;
import com.wheres.api.activity.domain.model.ActivityStatus;
import com.wheres.api.activity.domain.model.SkillLevel;
import com.wheres.api.alias.infrastructure.persistence.AliasEntity;
import com.wheres.api.category.infrastructure.persistence.CategoryEntity;
import com.wheres.api.address.infrastructure.persistence.AddressEntity;
import com.wheres.api.place.infrastructure.persistence.PlaceEntity;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "activities", indexes = {
        @Index(name = "idx_activities_slug", columnList = "slug"),
        @Index(name = "idx_activities_owner_account", columnList = "owner_account_id"),
        @Index(name = "idx_activities_status", columnList = "status"),
        @Index(name = "idx_activities_place", columnList = "place_id"),
        @Index(name = "idx_activities_next_occurrence", columnList = "next_occurrence")
})
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = "id")
public class ActivityEntity {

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

    @Column(nullable = false, length = 120)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "place_id")
    private PlaceEntity placeEntity;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "address_id")
    private AddressEntity addressEntity;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private CategoryEntity categoryEntity;

    @OneToMany(mappedBy = "activity", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<ActivityScheduleEntity> schedules = new ArrayList<>();

    @Column(name = "is_free", nullable = false)
    private boolean free = true;

    @Column(precision = 12, scale = 2)
    private BigDecimal price;

    @Column(length = 3)
    private String currency;

    @Enumerated(EnumType.STRING)
    @Column(name = "skill_level", nullable = false, length = 20)
    private SkillLevel skillLevel = SkillLevel.ALL;

    private Integer capacity;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ActivityStatus status = ActivityStatus.ACTIVE;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ActivitySource source = ActivitySource.MANUAL;

    @Column(name = "linked_community_alias_name", length = 100)
    private String linkedCommunityAliasName;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "activity_photos", joinColumns = @JoinColumn(name = "activity_id"))
    @Column(name = "photo_url")
    private List<String> photoUrls = new ArrayList<>();

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "activity_tags", joinColumns = @JoinColumn(name = "activity_id"))
    @Column(name = "tag", length = 100)
    private List<String> tags = new ArrayList<>();

    @Column(name = "participant_count", nullable = false)
    private int participantCount = 0;

    @Column(name = "next_occurrence")
    private Instant nextOccurrence;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
}
