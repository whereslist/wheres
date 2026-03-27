package com.wheres.api.shared.feature.infrastructure.persistence;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

@Entity
@Table(name = "availability_overrides", indexes = {
        @Index(name = "idx_availability_overrides_owner", columnList = "owner_id, owner_type"),
        @Index(name = "idx_availability_overrides_date", columnList = "owner_id, owner_type, override_date")
})
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = "id")
public class AvailabilityOverrideEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "owner_id", nullable = false)
    private UUID ownerId;

    @Column(name = "owner_type", nullable = false, length = 30)
    private String ownerType;

    @Column(name = "override_date", nullable = false)
    private LocalDate date;

    @Column(name = "start_time")
    private LocalTime startTime;

    @Column(name = "end_time")
    private LocalTime endTime;

    @Column(name = "available", nullable = false)
    private boolean available;
}
