package com.whereslist.api.placeOwner.infrastructure.persistence;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.whereslist.api.account.entity.Account;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "place_owners")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = "id")
public class PlaceOwnerEntity {

	/** The unique identifier for the place owner. */
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	/** The account of the place owner. */
	@JsonIgnore
	@OneToOne(cascade = CascadeType.MERGE, optional = false, fetch = FetchType.LAZY)
	private Account account;

}
