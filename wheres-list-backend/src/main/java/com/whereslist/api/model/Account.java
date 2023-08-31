package com.whereslist.api.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.Pattern;

@Entity
@Table(name = "account", uniqueConstraints = { @UniqueConstraint(columnNames = { "login", "email", "hash", "salt" }) })
public final class Account {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "login", nullable = false)
	@Pattern(regexp = "^[a-zA-Z0-9]+$", message = "The login must contain only letters and numbers")
	private String login;

	@Column(name = "email")
	private String email;

	@Column(name = "hash", nullable = false)
	private String hash;

	@Column(name = "salt", nullable = false)
	private String salt;

}
