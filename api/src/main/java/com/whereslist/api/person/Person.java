package com.whereslist.api.person;

import java.io.Serializable;

import org.hibernate.validator.constraints.Length;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.whereslist.api.account.Account;
import com.whereslist.api.alias.Alias;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "persons", indexes = { @Index(name = "idx_alias", columnList = "alias", unique = true) })
public final class Person implements Serializable {

	/** The serialVersionUID. */
	private static final long serialVersionUID = -7743987892433662397L;

	/** The unique identifier of the person account. */
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	/** The account of the person. */
	@JsonIgnore
	@NotNull(message = "The account cannot be null")
	@OneToOne
	@Valid
	private Account account;

	/** The alias of the person. */
	@OneToOne
	@Column(unique = true)
	private Alias alias;

	/** The name of the person. */
	@Column(length = 60, nullable = false)
	@Length(min = 1, max = 60)
	@NotBlank(message = "The name cannot be blank")
	private String name;

	/** (Optional) The optional description of the person. */
	@Column(length = 120)
	@Length(max = 120)
	private String description;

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

	public Alias getAlias() {
		return alias;
	}

	public void setAlias(Alias alias) {
		this.alias = alias;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

}
