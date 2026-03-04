package com.wheres.api.agenda.infrastructure.persistence;

import com.wheres.api.agenda.domain.model.AgendaItemType;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

@Entity
@Table(name = "agenda_items", indexes = {
        @Index(name = "idx_agenda_account", columnList = "account_id"),
        @Index(name = "idx_agenda_account_date", columnList = "account_id, scheduled_date"),
        @Index(name = "idx_agenda_created", columnList = "created_at")
})
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = "id")
public class AgendaItemEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "account_id", nullable = false)
    private UUID accountId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AgendaItemType type;

    @Column(name = "linked_place_alias_name", length = 30)
    private String linkedPlaceAliasName;

    @Column(length = 150)
    private String title;

    @Column(name = "scheduled_date", nullable = false)
    private LocalDate scheduledDate;

    @Column(name = "scheduled_start_time")
    private LocalTime scheduledStartTime;

    @Column(name = "scheduled_end_time")
    private LocalTime scheduledEndTime;

    @Column(name = "location_name", length = 150)
    private String locationName;

    @Column(length = 500)
    private String notes;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;
}
