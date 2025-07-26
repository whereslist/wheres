package com.wheres.api.service;

import com.wheres.api.shared.feature.infrastructure.persistence.PriceEmbeddable;
import jakarta.persistence.*;
import lombok.*;

/**
 * The services offered and their respective prices. Can be null.
 * 
 * @since 1.0
 * @author Pedro Lucas
 */
@Entity
@Table(name = "services")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = {"id", "name"})
public final class Service {

	/** The unique identifier of the service. */
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	/** The name of the service. */
	@Column(length = 30, nullable = false, unique = true)
	private String name;

	/** The price of the service. Can be null. */
	@Embedded
	private PriceEmbeddable priceEmbeddable;
}