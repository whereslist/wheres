package com.whereslist.api.account;

import java.io.Serializable;
import java.time.LocalDate;

import org.hibernate.validator.constraints.Length;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.whereslist.api.accountSecurityDetail.AccountSecurityDetail;
import com.whereslist.api.person.Person;
import com.whereslist.api.shared.enumerator.Role;
import com.whereslist.api.shared.validation.annotation.ValidPassword;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;

/**
 * The Account entity represents user account information in the application. It
 * implements the UserDetails interface for Spring Security integration.
 * 
 * @since 1.0
 * @author Pedro Lucas
 */
@Entity
@Table(name = "accounts", uniqueConstraints = { @UniqueConstraint(columnNames = { "username" }) })
public final class Account implements Serializable {

	/** The serialVersionUID. */
	private static final long serialVersionUID = 221625420706334299L;

	/** The unique identifier for the account. */
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	/** The user name for authentication. Must contain only letters and numbers. */
	@Column(length = 23, nullable = false, unique = true)
	@Length(min = 6, max = 23)
	@NotBlank(message = "The username cannot be blank")
	@Pattern(regexp = "^(?=.*[a-zA-Z])(?=.*\\d)[a-zA-Z\\d]+$", message = "The username must contain only letters (at least one letter) and numbers (at least one number)")
	private String username;

	/**
	 * The password for authentication. Must contain at least one letter and one
	 * number.
	 */
	@Column(name = "password", nullable = false)
	@JsonIgnore
	@NotBlank(message = "The password cannot be blank")
	@ValidPassword
	private String password;

	/** The first name of the account holder. */
	@Column(length = 30, nullable = false)
	@Length(min = 1, max = 30)
	@NotBlank(message = "The name cannot be blank")
	private String firstName;

	/** (Optional) The last name or surname of the account holder. */
	@Column(length = 30)
	@Length(max = 30)
	private String lastName;

	/** The security information of the account. */
	@OneToOne(cascade = CascadeType.ALL, mappedBy = "account", optional = false, orphanRemoval = true)
	private AccountSecurityDetail accountSecurityDetail;

	/** The person of the account. */
	@JsonIgnore
	@OneToOne(cascade = CascadeType.ALL, mappedBy = "account", optional = false, orphanRemoval = true)
	private Person person;

	/** The creation date of the account. Must be in the past or future. */
	@Column(columnDefinition = "DATE", length = 10, nullable = false)
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
	@PastOrPresent(message = "The creation date must be in the past or present.")
	private LocalDate createdAt;

	/**
	 * The expiration date of the account. The date is defined as six years after
	 * the creation date. Must be in the present or future.
	 */
	@Column(columnDefinition = "DATE", length = 10, nullable = false)
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
	@FutureOrPresent(message = "The expiration date must be in the future or present.")
	private LocalDate expiresAt;

	/** Indicates whether it is account non expired. False by default. */
	@Column(columnDefinition = "boolean default false", nullable = false)
	private boolean isAccountNonExpired;

	/** Indicates whether it is account non locked. False by default. */
	@Column(columnDefinition = "boolean default false", nullable = false)
	private boolean isAccountNonLocked;

	/**
	 * Indicates whether it is account with credentials non expired. False by
	 * default.
	 */
	@Column(columnDefinition = "boolean default false", nullable = false)
	private boolean isCredentialsNonExpired;

	/** Indicates whether it is enabled. False by default. */
	@Column(columnDefinition = "boolean default false", nullable = false)
	private boolean isEnabled;

	/** The role of the account in the system. */
	@Column(name = "role", nullable = false)
	@Enumerated(EnumType.STRING)
	private Role role;

	public Account() {
		this.createdAt = LocalDate.now();
		this.expiresAt = LocalDate.now().plusYears(6);
	}

	public Account(LocalDate createdAt, LocalDate expiresAt) {
		this.createdAt = createdAt;
		this.expiresAt = expiresAt;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public String getFirstName() {
		return firstName;
	}

	public void setFirstName(String firstName) {
		this.firstName = firstName;
	}

	public String getLastName() {
		return lastName;
	}

	public void setLastName(String lastName) {
		this.lastName = lastName;
	}

	public AccountSecurityDetail getSecurityDetail() {
		return accountSecurityDetail;
	}

	public void setSecurityDetail(AccountSecurityDetail accountSecurityDetail) {
		this.accountSecurityDetail = accountSecurityDetail;
	}

	public Person getPerson() {
		return person;
	}

	public void setPerson(Person person) {
		this.person = person;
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

	public Role getRole() {
		return role;
	}

	public void setRole(Role role) {
		this.role = role;
	}

	public boolean isAccountNonExpired() {
		return isAccountNonExpired;
	}

	public void setAccountNonExpired(boolean isAccountNonExpired) {
		this.isAccountNonExpired = isAccountNonExpired;
	}

	public boolean isAccountNonLocked() {
		return isAccountNonLocked;
	}

	public void setAccountNonLocked(boolean isAccountNonLocked) {
		this.isAccountNonLocked = isAccountNonLocked;
	}

	public boolean isCredentialsNonExpired() {
		return isCredentialsNonExpired;
	}

	public void setCredentialsNonExpired(boolean isCredentialsNonExpired) {
		this.isCredentialsNonExpired = isCredentialsNonExpired;
	}

	public boolean isEnabled() {
		return isEnabled;
	}

	public void setEnabled(boolean isEnabled) {
		this.isEnabled = isEnabled;
	}

}
