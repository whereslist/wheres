package com.whereslist.api.placeOwner;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.whereslist.api.account.Account;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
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
@Table(name = "place_owners", uniqueConstraints = {
		@UniqueConstraint(columnNames = { "account_id", "place_id" }) })
public class PlaceOwner {

	/** The unique identifier for the place owner. */
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	/** The user account of the owner. */
	@JoinColumn(name = "account_id", unique = true)
	@JsonIgnore
	@NotNull(message = "The user account cannot be null")
	@OneToOne(cascade = CascadeType.PERSIST, fetch = FetchType.EAGER)
	@Valid
	private Account account;

	/** The place id that refers to the place of the place owner. */
	@Column(name = "place_id")
	@JsonIgnore
	@NotNull(message = "The place id cannot be null")
	private Long placeId;

	public PlaceOwner() {
	}

	public PlaceOwner(Account account, Long placeId) {
		this.account = account;
		this.placeId = placeId;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Long getPlaceId() {
		return placeId;
	}

	public void setPlaceId(Long placeId) {
		this.placeId = placeId;
	}

	public Account getAccount() {
		return account;
	}

	public void setAccount(Account account) {
		this.account = account;
	}

}
