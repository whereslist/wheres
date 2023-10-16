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
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;

/**
 * The Account entity represents user account information in the application. It
 * implements the UserDetails interface for Spring Security integration.
 * 
 * @since 1.0
 * @author Pedro Lucas
 */
@Entity
@Table(name = "account", uniqueConstraints = { @UniqueConstraint(columnNames = { "username", "password", "email" }) })
public final class Account implements UserDetails {

	/**
	 * The serialVersionUID.
	 */
	private static final long serialVersionUID = 221625420706334299L;

	/** The unique identifier for the account. */
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	/** The username for authentication. Must contain only letters and numbers. */
	@Column(length = 23, nullable = false, unique = true)
	@Length(min = 1, max = 23)
	@NotBlank(message = "The nickname cannot be blank")
	@Pattern(regexp = "^[a-zA-Z0-9]+$", message = "The username must contain only letters and numbers")
	private String username;

	/** The password for authentication. */
	@Column(name = "password", nullable = false)
	@Length(min = 6)
	private String password;

	/** The first name of the account holder. */
	@Column(length = 20, nullable = false)
	@Length(min = 1, max = 20)
	private String name;

	/** (Optional) The last name or surname of the account holder. */
	@Column(length = 20)
	@Length(min = 1, max = 20)
	private String surname;

	/** The email address associated with the account. */
	@Column(nullable = false, unique = true)
	@Email(message = "The email should be valid")
	@Length(min = 7)
	private String email;

	/** The date of birth of the account holder. Must be in the past. */
	@Column(columnDefinition = "DATE", length = 10, nullable = false)
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
	@Past(message = "The date of birth must be in the past.")
	private LocalDate dateOfBirth;

	/** The role of the account in the system. */
	@Column(name = "role", nullable = false)
	@Enumerated(EnumType.STRING)
	private Role role;

	public Account() {
	}

	public Account(String username, String password, String name, String surname, String email, LocalDate dateOfBirth,
			Role role) {
		this.username = username;
		this.password = password;
		this.name = name;
		this.surname = surname;
		this.email = email;
		this.dateOfBirth = dateOfBirth;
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
		return true;
	}

	@Override
	public boolean isAccountNonLocked() {
		return true;
	}

	@Override
	public boolean isCredentialsNonExpired() {
		return true;
	}

	@Override
	public boolean isEnabled() {
		return true;
	}

}
