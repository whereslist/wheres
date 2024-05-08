package com.whereslist.api.event;

import org.hibernate.validator.constraints.Length;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.whereslist.api.account.Account;
import com.whereslist.api.alias.Alias;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "events")
public final class Event {

	/** The unique identifier of the event. */
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	/* The account of the event. */
	@JsonIgnore
	@NotNull(message = "The account cannot be null")
	@OneToOne
	@Valid
	private Account account;

	/** The alias of the event. */
	@OneToOne
	private Alias alias;

	/** The name of the event. */
	@Column(length = 60, nullable = false)
	@Length(min = 1, max = 60)
	@NotBlank(message = "The name cannot be blank")
	private String name;

	/** (Optional) The optional description of the event. */
	@Column(length = 120)
	@Length(max = 120)
	private String description;
	
	
	
}
