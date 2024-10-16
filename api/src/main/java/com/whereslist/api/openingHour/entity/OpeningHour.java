package com.whereslist.api.openingHour.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.*;

import java.time.LocalTime;

/**
 * The opening and closing time on a day of the week. Can be null.
 * 
 * @since 1.0
 * @author Pedro Lucas
 */
@Entity
@Table(name = "opening_hours")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = {"id", "dayOfWeek"})
public final class OpeningHour {

	/** The unique identifier of the opening hour. */
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	/* The day of the week. */
	@Column(name = "day_of_week", nullable = false)
	@Min(value = 1, message = "The day must be at least 1")
	@Max(value = 7, message = "The day must be at most 7")
	private int dayOfWeek;

	/* The opening time in a period of the day. */
	@Column(length = 5, nullable = false)
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "HH:mm")
	private LocalTime openingTime;

	/* The closing time in a period of the day. */
	@Column(length = 5, nullable = false)
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "HH:mm")
	private LocalTime closingTime;

}
