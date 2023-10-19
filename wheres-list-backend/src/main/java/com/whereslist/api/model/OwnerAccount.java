package com.whereslist.api.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "owner_account", uniqueConstraints = { @UniqueConstraint(columnNames = { "place_id", "account_id" }) })
public class OwnerAccount {

	/** The unique identifier for the owner. */
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	/** X */
	@JoinColumn(name = "place_id", unique = true)
	@NotNull(message = "The place cannot be null")
	@OneToOne(cascade = CascadeType.ALL, fetch = FetchType.EAGER, orphanRemoval = true)
	@Valid
	private Place place;

	/** X */
	@JoinColumn(name = "account_id", unique = true)
	@NotNull(message = "The user account cannot be null")
	@OneToOne(cascade = CascadeType.ALL, fetch = FetchType.EAGER, orphanRemoval = true)
	@Valid
	private Account account;

}
