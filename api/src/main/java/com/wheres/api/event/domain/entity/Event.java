package com.wheres.api.event.domain.entity;

import com.wheres.api.address.domain.entity.Address;
import com.wheres.api.alias.domain.entity.Alias;
import com.wheres.api.alias.domain.model.AliasType;
import com.wheres.api.event.domain.model.EventStatus;
import com.wheres.api.event.domain.model.EventType;
import com.wheres.api.event.domain.model.VinculationMode;
import com.wheres.api.place.domain.entity.Place;
import com.wheres.api.shared.feature.domain.entity.Profile;
import lombok.*;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * Represents an event that occurs at a specific time and optionally at a place.
 * Unlike a Place (which is permanent), an Event has a lifecycle and temporality.
 *
 * @author Pedro Lucas
 * @since 1.0
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = {"id"})
@ToString(of = {"id"})
public class Event implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private UUID id;
    private Profile profile;
    private Alias alias;
    private Alias ownerAlias;
    private UUID ownerAccountId;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private EventType eventType;
    private EventStatus status;
    private Integer capacity;
    private String externalUrl;
    private Place place;
    /** Address for events not linked to a registered Place */
    private Address address;

    /** Whether the event should be listed on the public profile of its owner alias. */
    @Builder.Default
    private boolean listedOnProfile = true;

    /** Optional long-form description written by the event organizer (shown in the Info tab). */
    private String about;

    private java.util.List<String> tags = new java.util.ArrayList<>();

    private java.util.List<ScheduleItem> scheduleItems = new java.util.ArrayList<>();

    @Builder.Default
    private Set<UUID> confirmedParticipantsIds = new HashSet<>();

    // ── Hierarchy fields ──────────────────────────────────────────────────────

    /**
     * Alias name of the parent event, if this event is a sub-event.
     * Null when this event is a top-level event.
     */
    private String parentAliasName;

    /**
     * Whether the parent event has approved this event's link.
     * Automatically true when the parent's {@link VinculationMode} is {@code OPEN},
     * depends on requester role for {@code STAFF_ONLY}, and false by default for {@code MODERATED}.
     */
    private boolean parentApproved;

    /**
     * Controls how this event handles incoming linking requests from potential child events.
     * Defaults to {@link VinculationMode#OPEN}.
     */
    @Builder.Default
    private VinculationMode vinculationMode = VinculationMode.OPEN;

    /**
     * Convenience method to get the event name.
     */
    public String getName() {
        return this.profile != null ? this.profile.getName() : null;
    }

    /**
     * Convenience method to set the event name.
     */
    public void setName(String name) {
        if (this.profile == null) {
            this.profile = new Profile();
        }
        this.profile.setName(name);
    }

    /**
     * Convenience method to get the event description.
     */
    public String getDescription() {
        return this.profile != null ? this.profile.getDescription() : null;
    }

    /**
     * Convenience method to set the event description.
     */
    public void setDescription(String description) {
        if (this.profile == null) {
            this.profile = new Profile();
        }
        this.profile.setDescription(description);
    }

    /**
     * Convenience method to get the event photo URL.
     */
    public String getPhotoUrl() {
        return this.profile != null ? this.profile.getPhotoUrl() : null;
    }

    /**
     * Convenience method to set the event photo URL.
     */
    public void setPhotoUrl(String photoUrl) {
        if (this.profile == null) {
            this.profile = new Profile();
        }
        this.profile.setPhotoUrl(photoUrl);
    }

    /**
     * Convenience method to get the alias name.
     */
    public String getAliasName() {
        return this.alias != null ? this.alias.getAliasName() : null;
    }

    /**
     * Convenience method to set the alias name.
     */
    public void setAliasName(String aliasName) {
        if (this.alias == null) {
            this.alias = new Alias();
        }
        this.alias.setAliasName(aliasName);
    }

    /**
     * Checks if the event has reached its capacity.
     */
    public boolean isFull() {
        if (capacity == null || capacity <= 0) {
            return false;
        }
        int confirmedCount = (confirmedParticipantsIds == null) ? 0 : confirmedParticipantsIds.size();
        return confirmedCount >= capacity;
    }

    /**
     * Determines if the event is in the past based on status or end date.
     */
    public boolean isPastEvent() {
        return this.status == EventStatus.FINISHED ||
                this.status == EventStatus.CANCELED ||
                (this.endDate != null && LocalDateTime.now().isAfter(this.endDate));
    }

    /**
     * Determines if the event is currently happening.
     * An event is considered happening if:
     * - Status is ONGOING, OR
     * - Current time is after startDate and (before endDate OR endDate is null)
     */
    public boolean isHappening() {
        if (this.status == EventStatus.ONGOING) {
            return true;
        }
        if (this.startDate == null) {
            return false;
        }
        // If explicitly finished or canceled, it's not happening
        if (this.status == EventStatus.FINISHED || this.status == EventStatus.CANCELED) {
            return false;
        }
        LocalDateTime now = LocalDateTime.now();
        // started if now >= startDate
        boolean hasStarted = !now.isBefore(this.startDate);
        // not ended if no endDate is provided or now <= endDate
        boolean notEnded = this.endDate == null || !now.isAfter(this.endDate);
        // treat published events without an endDate as ongoing once started
        return hasStarted && notEnded && this.status == EventStatus.PUBLISHED;
    }

    /**
     * Gets the number of confirmed participants.
     */
    public int getConfirmedCount() {
        return confirmedParticipantsIds != null ? confirmedParticipantsIds.size() : 0;
    }

    /**
     * Adds a participant to the event.
     *
     * @return true if added successfully, false if already at capacity or already confirmed
     */
    public boolean confirmParticipant(UUID participantId) {
        if (participantId == null) {
            return false;
        }
        if (isFull()) {
            return false;
        }
        if (confirmedParticipantsIds == null) {
            confirmedParticipantsIds = new HashSet<>();
        }
        return confirmedParticipantsIds.add(participantId);
    }

    /**
     * Removes a participant from the event.
     *
     * @return true if removed successfully
     */
    public boolean removeParticipant(UUID participantId) {
        if (participantId == null || confirmedParticipantsIds == null) {
            return false;
        }
        return confirmedParticipantsIds.remove(participantId);
    }

    /**
     * Checks if a user has confirmed participation.
     */
    public boolean isParticipantConfirmed(UUID participantId) {
        return confirmedParticipantsIds != null && confirmedParticipantsIds.contains(participantId);
    }

    /**
     * Gets the place name if a place is associated.
     */
    public String getPlaceName() {
        return place != null ? place.getName() : null;
    }

    /**
     * Gets the place alias name if a place is associated.
     */
    public String getPlaceAliasName() {
        return place != null ? place.getAliasName() : null;
    }

    public String getOwnerAliasName() {
        return ownerAlias != null ? ownerAlias.getAliasName() : null;
    }

    public AliasType getOwnerAliasType() {
        return ownerAlias != null ? ownerAlias.getAliasType() : null;
    }

    public void setOwnerAlias(Alias ownerAlias) {
        this.ownerAlias = ownerAlias;
    }

    /**
     * Gets the formatted address from the associated place or the event's own address.
     */
    public String getAddressFormatted() {
        if (place != null && place.getAddress() != null) {
            return place.getAddress().getDisplayAddressOrFallback();
        }
        if (address != null) {
            return address.getDisplayAddressOrFallback();
        }
        return null;
    }
}
