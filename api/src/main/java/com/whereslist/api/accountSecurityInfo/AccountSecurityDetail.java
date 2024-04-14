package com.whereslist.api.accountSecurityInfo;

import java.io.Serializable;
import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.whereslist.api.account.Account;
import com.whereslist.api.nationality.Nationality;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Past;

/**
 * @since 1.0
 * @author Pedro Lucas
 */
@Entity
@Table(name = "account_security_details")
public final class AccountSecurityDetail implements Serializable {

	/**
	 * The serialVersionUID.
	 */
	private static final long serialVersionUID = 3585858950258340583L;

	/** The unique identifier for the account security detail. */
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	/** The account. */
	@OneToOne
	@JoinColumn(name = "account_id")
	@JsonIgnore
	private Account account;

	/** The country ID of the account holder. */
	@Column(name = "country_id_number", nullable = false)
	@JsonIgnore
	@NotBlank(message = "The ID cannot be blank")
	private String countryIDNumber;

	/** The date of birth of the account holder. Must be in the past. */
	@Column(columnDefinition = "DATE", length = 10, nullable = false)
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
	@Past(message = "The date of birth must be in the past.")
	private LocalDate dateOfBirth;

	/** The nationality of the account holder. */
	@OneToOne(cascade = CascadeType.PERSIST, optional = false, orphanRemoval = true)
	private Nationality nationality;

	/** The pin code to confirm the account. */
	@Column(name = "pin_code", nullable = false)
	@JsonIgnore
	private String pinCode;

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

	public String getCountryIDNumber() {
		return countryIDNumber;
	}

	public void setCountryIDNumber(String countryIDNumber) {
		this.countryIDNumber = countryIDNumber;
	}

	public LocalDate getDateOfBirth() {
		return dateOfBirth;
	}

	public void setDateOfBirth(LocalDate dateOfBirth) {
		this.dateOfBirth = dateOfBirth;
	}

	public Nationality getNationality() {
		return nationality;
	}

	public void setNationality(Nationality nationality) {
		this.nationality = nationality;
	}

	public String getPinCode() {
		return pinCode;
	}

	public void setPinCode(String pinCode) {
		this.pinCode = pinCode;
	}

}
