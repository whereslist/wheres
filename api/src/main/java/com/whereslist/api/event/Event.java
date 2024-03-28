package com.whereslist.api.event;

import org.hibernate.validator.constraints.Length;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "Events")
public class Event {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	/** The name of the event. */
	@Column(length = 60, nullable = false)
	@Length(min = 1, max = 60)
	@NotBlank(message = "The name cannot be blank")
	private String name;
	
	private String description;

	/* The account id that refers to the owner of the event. */
	@Column(name = "account_id")
	@NotNull(message = "The account id cannot be null")
	private Long accountId;

	
}
