package com.whereslist.api.placeOwner;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.whereslist.api.account.Account;
import com.whereslist.api.place.Place;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "place_owners")
public class PlaceOwner {

	/** The unique identifier for the place owner. */
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	/** The account of the place owner. */
	@JsonIgnore
	@OneToOne(cascade = CascadeType.MERGE, optional = false)
	private Account account;

	/** The places of the owner. */
	@JsonIgnore
	@OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY, mappedBy="placeOwner", orphanRemoval = true)
	private List<Place> places;

	public PlaceOwner() {
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Account getAccount() {
		return account;
	}

	public void setAccount(Account account) {
		this.account = account;
	}

	public List<Place> getPlaces() {
		return places;
	}

	public void setPlaces(List<Place> places) {
		this.places = places;
	}

}
