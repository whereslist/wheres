package com.whereslist.api.model;

import java.io.Serializable;

import org.hibernate.validator.constraints.Length;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.Embedded;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * @since 1.0
 * @author Pedro Lucas
 */
@Embeddable
public final class AccountHolderInformation implements Serializable {

	/**
	 * The serialVersionUID.
	 */
	private static final long serialVersionUID = 4089056018657825205L;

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

	/** The nationality of the account holder. */
	@Column(length = 30, nullable = false)
	@Length(min = 1, max = 30)
	@NotBlank(message = "The nationality cannot be blank")
	private String nationality;

	/** The security information of the account holder. */	
	@Embedded
	@Valid
	private AccountHolderSecurityInformation securityInformation;

	public AccountHolderInformation() {
	}

	public AccountHolderInformation(String name, String surname, String email, String nationality,
			AccountHolderSecurityInformation securityInformation) {
		this.name = name;
		this.surname = surname;
		this.email = email;
		this.nationality = nationality;
		this.securityInformation = securityInformation;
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

	public String getNationality() {
		return nationality;
	}

	public void setNationality(String nationality) {
		this.nationality = nationality;
	}

	public AccountHolderSecurityInformation getSecurityInformation() {
		return securityInformation;
	}

	public void setSecurityInformation(AccountHolderSecurityInformation securityInformation) {
		this.securityInformation = securityInformation;
	}

}
