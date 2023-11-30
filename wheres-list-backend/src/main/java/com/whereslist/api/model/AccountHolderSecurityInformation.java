package com.whereslist.api.model;

import java.io.Serializable;
import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.FetchType;
import jakarta.persistence.OneToOne;
import jakarta.validation.constraints.Past;

/**
 * @since 1.0
 * @author Pedro Lucas
 */
@Embeddable
public final class AccountHolderSecurityInformation implements Serializable {

	/**
	 * The serialVersionUID.
	 */
	private static final long serialVersionUID = 3585858950258340583L;

	/** The date of birth of the account holder. Must be in the past. */
	@Column(columnDefinition = "DATE", length = 10, nullable = false)
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
	@Past(message = "The date of birth must be in the past.")
	private LocalDate dateOfBirth;

	/** The account holder's affiliation with his mother by name. */
	private String filiation;

	/** The place of birth of the account holder. */
	private String placeOfBirth;

	/** The first security question to confirm the identity of an account holder. */
	@JsonIgnore
	@OneToOne(cascade = CascadeType.PERSIST, fetch = FetchType.EAGER, mappedBy = "account")
	private AccountSecurityQuestion securityQuestionOne;

	/**
	 * (Optional) The second security question to confirm the identity of an account
	 * holder.
	 */
	@JsonIgnore
	@OneToOne(cascade = CascadeType.PERSIST, fetch = FetchType.EAGER, mappedBy = "account")
	private AccountSecurityQuestion securityQuestionTwo;

	public AccountHolderSecurityInformation() {
	}

	public AccountHolderSecurityInformation(LocalDate dateOfBirth, String filiation, String placeOfBirth,
			AccountSecurityQuestion securityQuestionOne, AccountSecurityQuestion securityQuestionTwo) {
		this.dateOfBirth = dateOfBirth;
		this.filiation = filiation;
		this.placeOfBirth = placeOfBirth;
		this.securityQuestionOne = securityQuestionOne;
		this.securityQuestionTwo = securityQuestionTwo;
	}

	public LocalDate getDateOfBirth() {
		return dateOfBirth;
	}

	public void setDateOfBirth(LocalDate dateOfBirth) {
		this.dateOfBirth = dateOfBirth;
	}

	public String getFiliation() {
		return filiation;
	}

	public void setFiliation(String filiation) {
		this.filiation = filiation;
	}

	public String getPlaceOfBirth() {
		return placeOfBirth;
	}

	public void setPlaceOfBirth(String placeOfBirth) {
		this.placeOfBirth = placeOfBirth;
	}

	public AccountSecurityQuestion getSecurityQuestionOne() {
		return securityQuestionOne;
	}

	public void setSecurityQuestionOne(AccountSecurityQuestion securityQuestionOne) {
		this.securityQuestionOne = securityQuestionOne;
	}

	public AccountSecurityQuestion getSecurityQuestionTwo() {
		return securityQuestionTwo;
	}

	public void setSecurityQuestionTwo(AccountSecurityQuestion securityQuestionTwo) {
		this.securityQuestionTwo = securityQuestionTwo;
	}

}
