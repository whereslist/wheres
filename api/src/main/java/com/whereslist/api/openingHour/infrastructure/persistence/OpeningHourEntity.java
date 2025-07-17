package com.whereslist.api.openingHour.infrastructure.persistence;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.whereslist.api.shared.validation.annotation.ValidDay;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalTime;

/**
 * The opening and closing time on a day of the week. Can be null.
 *
 * @author Pedro Lucas
 * @since 1.0
 */
@Entity
@Table(name = "opening_hours")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = {"id", "dayOfWeek"})
public final class OpeningHourEntity {

    /**
     * The unique identifier of the opening hour.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The day of the week.
     */
    @Column(name = "day_of_week", nullable = false)
    @ValidDay
    private int dayOfWeek;

    /**
     * The opening time in a period of the day.
     */
    @Column(length = 5, nullable = false)
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "HH:mm")
    private LocalTime openingTime;

    /**
     * The closing time in a period of the day.
     */
    @Column(length = 5, nullable = false)
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "HH:mm")
    private LocalTime closingTime;
}
