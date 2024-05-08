package com.whereslist.api.person;

import java.io.Serializable;
import java.time.LocalDate;

import org.hibernate.validator.constraints.Length;

import com.fasterxml.jackson.annotation.JsonFormat;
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
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;

@Entity
@Table(name = "persons")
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

	/**
	 * The date of creation of the person account. Must be in the past or present.
	 */
	@Column(columnDefinition = "DATE", length = 10, nullable = false)
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
	@PastOrPresent(message = "The date of creation must be in the past or present.")
	private LocalDate createdAt;

	/**
	 * The date of expiration of the person account. The date is defined as six
	 * years after the date of creation. Must be in the present or future.
	 */
	@Column(columnDefinition = "DATE", length = 10, nullable = false)
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
	@FutureOrPresent(message = "The date of expiration must be in the future or present.")
	private LocalDate expiresAt;

	public Person() {
		this.createdAt = LocalDate.now();
		this.expiresAt = LocalDate.now().plusYears(6);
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

	public LocalDate getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(LocalDate createdAt) {
		this.createdAt = createdAt;
	}

	public LocalDate getExpiresAt() {
		return expiresAt;
	}

	public void setExpiresAt(LocalDate expiresAt) {
		this.expiresAt = expiresAt;
	}

	public void renewExpirationDate() {
		LocalDate currentDate = LocalDate.now();
		if (currentDate.isEqual(expiresAt) || currentDate.isAfter(currentDate)) {
			expiresAt = currentDate.plusYears(6);
		}
	}

}
