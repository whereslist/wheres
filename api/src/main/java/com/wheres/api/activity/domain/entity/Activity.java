package com.wheres.api.activity.domain.entity;

import com.wheres.api.activity.domain.model.ActivitySource;
import com.wheres.api.activity.domain.model.ActivityStatus;
import com.wheres.api.activity.domain.model.RecurrenceType;
import com.wheres.api.activity.domain.model.SkillLevel;
import com.wheres.api.address.domain.entity.Address;
import com.wheres.api.alias.domain.entity.Alias;
import com.wheres.api.alias.domain.model.AliasType;
import com.wheres.api.category.domain.entity.Category;
import com.wheres.api.place.domain.entity.Place;
import lombok.*;

import java.math.BigDecimal;
import java.time.*;
import java.time.temporal.TemporalAdjusters;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@Builder
@EqualsAndHashCode(of = "id")
@ToString(of = {"id", "slug", "title"})
public class Activity {

    private UUID id;
    private String slug;
    private UUID ownerAccountId;
    private Alias ownerAlias;

    private String title;
    private String description;

    private Place place;
    /** Address for activities not linked to a registered Place */
    private Address address;
    private Category category;

    private List<ActivitySchedule> schedules;

    private boolean free;
    private BigDecimal price;
    private String currency;

    private SkillLevel skillLevel;
    private Integer capacity;

    private ActivityStatus status;
    private ActivitySource source;

    private String linkedCommunityAliasName;

    private List<String> photoUrls;
    private List<String> tags;

    private int participantCount;
    private Instant nextOccurrence;

    private Instant createdAt;
    private Instant updatedAt;

    public Activity(UUID id, String slug, UUID ownerAccountId, Alias ownerAlias,
                    String title, String description, Place place, Address address,
                    Category category,
                    List<ActivitySchedule> schedules, boolean free, BigDecimal price,
                    String currency, SkillLevel skillLevel, Integer capacity,
                    ActivityStatus status, ActivitySource source,
                    String linkedCommunityAliasName, List<String> photoUrls,
                    List<String> tags, int participantCount, Instant nextOccurrence,
                    Instant createdAt, Instant updatedAt) {

        if (ownerAccountId == null) throw new IllegalArgumentException("ownerAccountId cannot be null");
        if (ownerAlias == null) throw new IllegalArgumentException("ownerAlias cannot be null");
        if (title == null || title.isBlank()) throw new IllegalArgumentException("title cannot be blank");
        if (place == null && address == null) {
            throw new IllegalArgumentException("Location is required: select a place or provide an address");
        }

        this.id = id;
        this.slug = slug;
        this.ownerAccountId = ownerAccountId;
        this.ownerAlias = ownerAlias;
        this.title = title;
        this.description = description;
        this.place = place;
        this.address = address;
        this.category = category;
        this.schedules = schedules != null ? schedules : List.of();
        this.free = free;
        this.price = price;
        this.currency = currency != null ? currency : "BRL";
        this.skillLevel = skillLevel != null ? skillLevel : SkillLevel.ALL;
        this.capacity = capacity;
        this.status = status != null ? status : ActivityStatus.ACTIVE;
        this.source = source != null ? source : ActivitySource.MANUAL;
        this.linkedCommunityAliasName = linkedCommunityAliasName;
        this.photoUrls = photoUrls != null ? photoUrls : List.of();
        this.tags = tags != null ? tags : List.of();
        this.participantCount = participantCount;
        this.nextOccurrence = nextOccurrence;
        this.createdAt = createdAt != null ? createdAt : Instant.now();
        this.updatedAt = updatedAt != null ? updatedAt : this.createdAt;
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

    public Address getEffectiveAddress() {
        if (place != null && place.getEffectiveAddress() != null) {
            return place.getEffectiveAddress();
        }
        return address;
    }

    public String getAddressFormatted() {
        Address eff = getEffectiveAddress();
        return eff != null ? eff.getDisplayAddressOrFallback() : null;
    }

    /**
     * Calculates the next occurrence based on schedules and the place's timezone.
     * Returns null if no schedules or all are in the past this cycle.
     */
    public Instant calculateNextOccurrence(ZoneId timezone) {
        if (schedules == null || schedules.isEmpty() || status != ActivityStatus.ACTIVE) {
            return null;
        }

        ZonedDateTime now = ZonedDateTime.now(timezone);

        return schedules.stream()
                .map(s -> nextOccurrenceForSchedule(s, now, timezone))
                .min(Comparator.naturalOrder())
                .orElse(null);
    }

    /**
     * Checks if any schedule matches the current day and time window.
     */
    public boolean isHappeningNow(ZoneId timezone) {
        if (schedules == null || schedules.isEmpty() || status != ActivityStatus.ACTIVE) {
            return false;
        }

        ZonedDateTime now = ZonedDateTime.now(timezone);
        int todayIso = now.getDayOfWeek().getValue();
        LocalTime currentTime = now.toLocalTime();

        return schedules.stream().anyMatch(s -> {
            if (!matchesDay(s, now)) return false;
            if (currentTime.isBefore(s.getStartTime())) return false;
            if (s.getEndTime() != null && currentTime.isAfter(s.getEndTime())) return false;
            return true;
        });
    }

    /**
     * Converts Wheres dayOfWeek (1=Sun..7=Sat) to Java DayOfWeek (1=Mon..7=Sun).
     */
    private static DayOfWeek wheresToJavaDayOfWeek(int wheres) {
        // Wheres: 1=Sun, 2=Mon, 3=Tue, 4=Wed, 5=Thu, 6=Fri, 7=Sat
        // Java:   1=Mon, 2=Tue, 3=Wed, 4=Thu, 5=Fri, 6=Sat, 7=Sun
        return wheres == 1 ? DayOfWeek.SUNDAY : DayOfWeek.of(wheres - 1);
    }

    private Instant nextOccurrenceForSchedule(ActivitySchedule schedule, ZonedDateTime now, ZoneId tz) {
        DayOfWeek targetDay = wheresToJavaDayOfWeek(schedule.getDayOfWeek());
        LocalTime startTime = schedule.getStartTime();

        // Try this week first
        ZonedDateTime candidate = now.with(TemporalAdjusters.nextOrSame(targetDay))
                .with(startTime);

        // If it's today but the time has passed, go to next occurrence
        if (!candidate.isAfter(now)) {
            candidate = now.with(TemporalAdjusters.next(targetDay)).with(startTime);
        }

        // Adjust for recurrence type
        if (schedule.getRecurrenceType() == RecurrenceType.BIWEEKLY) {
            // Simplified: if the candidate is next week, that's the biweekly occurrence
            // A proper implementation would track the anchor date
        } else if (schedule.getRecurrenceType() == RecurrenceType.MONTHLY_FIRST) {
            candidate = now.with(TemporalAdjusters.firstInMonth(targetDay)).with(startTime);
            if (!candidate.isAfter(now)) {
                candidate = now.plusMonths(1).with(TemporalAdjusters.firstInMonth(targetDay)).with(startTime);
            }
        } else if (schedule.getRecurrenceType() == RecurrenceType.MONTHLY_LAST) {
            candidate = now.with(TemporalAdjusters.lastInMonth(targetDay)).with(startTime);
            if (!candidate.isAfter(now)) {
                candidate = now.plusMonths(1).with(TemporalAdjusters.lastInMonth(targetDay)).with(startTime);
            }
        }

        return candidate.toInstant();
    }

    private boolean matchesDay(ActivitySchedule schedule, ZonedDateTime now) {
        DayOfWeek todayJava = now.getDayOfWeek();
        DayOfWeek scheduleJava = wheresToJavaDayOfWeek(schedule.getDayOfWeek());
        return scheduleJava == todayJava;
    }
}
