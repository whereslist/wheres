package com.whereslist.api.model;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

import org.hibernate.validator.constraints.Length;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.fasterxml.jackson.annotation.JsonFormat;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Past;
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
@Table(name = "user_account", uniqueConstraints = { @UniqueConstraint(columnNames = { "username" }) })
public final class Account implements UserDetails {

	/**
	 * The serialVersionUID.
	 */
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
	@Length(min = 6)
	@NotBlank(message = "The password cannot be blank")
	@Pattern(regexp = "^(?=.*[a-zA-Z])(?=.*\\d).{6,}$", message = "The password must contain at least one letter and one number")
	private String password;

	/** The first name of the account holder. */
	@Column(length = 20, nullable = false)
	@Length(min = 1, max = 20)
	@NotBlank(message = "The name cannot be blank")
	private String name;

	/** (Optional) The last name or surname of the account holder. */
	@Column(length = 20)
	@Length(max = 20)
	private String surname;

	/** The email address associated with the account. */
	@Column(nullable = false)
	@Email(message = "The email should be valid")
	@Length(min = 7)
	@NotBlank(message = "The email cannot be blank")
	private String email;

	/** The date of birth of the account holder. Must be in the past. */
	@Column(columnDefinition = "DATE", length = 10, nullable = false)
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
	@Past(message = "The date of birth must be in the past.")
	private LocalDate dateOfBirth;

	/** The country of origin of the account holder. */
	@Column(length = 30, nullable = false)
	@Length(min = 1, max = 30)
	@NotBlank(message = "The country of origin cannot be blank")
	private String countryOfOrigin;

	/** The creation date of the account holder. Must be in the past or future. */
	@Column(columnDefinition = "DATE", length = 10, nullable = false)
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
	@PastOrPresent(message = "The creation date must be in the past or present.")
	private LocalDate creationDate;

	/**
	 * The expiration date of the account holder. The date is defined as six years
	 * after the creation date. Must be in the present or future.
	 */
	@Column(columnDefinition = "DATE", length = 10, nullable = false)
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
	@FutureOrPresent(message = "The expiration date must be in the future or present.")
	private LocalDate expirationDate;

	/** Indicates whether it is account non expired. False by default. */
	private boolean isAccountNonExpired;

	/** Indicates whether it is account non locked. False by default. */
	private boolean isAccountNonLocked;

	/** Indicates whether it is enabled. False by default. */
	private boolean isEnabled;

	/** The role of the account in the system. */
	@Column(name = "role", nullable = false)
	@Enumerated(EnumType.STRING)
	private Role role;

	public Account() {
		this.creationDate = LocalDate.now();
		this.expirationDate = LocalDate.now().plusYears(6);
	}

	public Account(String username, String password, String name, String surname, String email, LocalDate dateOfBirth,
			String countryOfOrigin, boolean isAccountNonExpired, boolean isAccountNonLocked, boolean isEnabled,
			Role role) {
		this.username = username;
		this.password = password;
		this.name = name;
		this.surname = surname;
		this.email = email;
		this.dateOfBirth = dateOfBirth;
		this.countryOfOrigin = countryOfOrigin;
		this.creationDate = LocalDate.now();
		this.expirationDate = LocalDate.now().plusYears(6);
		this.isAccountNonExpired = isAccountNonExpired;
		this.isAccountNonLocked = isAccountNonLocked;
		this.isEnabled = isEnabled;
		this.role = role;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	@Override
	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	@Override
	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getSurname() {
		return surname;
	}

	public void setSurname(String surname) {
		this.surname = surname;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public LocalDate getDateOfBirth() {
		return dateOfBirth;
	}

	public void setDateOfBirth(LocalDate dateOfBirth) {
		this.dateOfBirth = dateOfBirth;
	}

	public String getCountryOfOrigin() {
		return countryOfOrigin;
	}

	public void setCountryOfOrigin(String countryOfOrigin) {
		this.countryOfOrigin = countryOfOrigin;
	}

	public LocalDate getCreationDate() {
		return creationDate;
	}

	public LocalDate setCreationDate(LocalDate creationDate) {
		return this.creationDate = creationDate;
	}

	public LocalDate getExpirationDate() {
		return expirationDate;
	}

	public void setExpirationDate(LocalDate expirationDate) {
		this.expirationDate = expirationDate;
	}

	public void renewExpirationDate() {
		LocalDate currentDate = LocalDate.now();
		if (currentDate.isEqual(expirationDate)) {
			expirationDate = currentDate.plusYears(6);
		}
	}

	public Role getRole() {
		return role;
	}

	public void setRole(Role role) {
		this.role = role;
	}

	@Override
	public Collection<? extends GrantedAuthority> getAuthorities() {
		if (this.role == Role.ROLE_ADMIN) {
			return List.of(new SimpleGrantedAuthority("ROLE_ADMIN"), new SimpleGrantedAuthority("ROLE_USER"));
		} else {
			return List.of(new SimpleGrantedAuthority("ROLE_USER"));
		}
	}

	@Override
	public boolean isAccountNonExpired() {
		return isAccountNonExpired;
	}

	public void setAccountNonExpired(boolean isAccountNonExpired) {
		this.isAccountNonExpired = isAccountNonExpired;
	}

	@Override
	public boolean isAccountNonLocked() {
		return isAccountNonLocked;
	}

	public void setAccountNonLocked(boolean isAccountNonLocked) {
		this.isAccountNonLocked = isAccountNonLocked;
	}

	@Override
	public boolean isCredentialsNonExpired() {
		return true;
	}

	@Override
	public boolean isEnabled() {
		return isEnabled;
	}

	public void setEnabled(boolean isEnabled) {
		this.isEnabled = isEnabled;
	}

}
