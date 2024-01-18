package com.whereslist.api.model;

import java.io.Serializable;
import java.time.LocalDate;

import org.hibernate.validator.constraints.Length;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Past;

/**
 * @since 1.0
 * @author Pedro Lucas
 */
@Embeddable
public final class SecurityInfo implements Serializable {

	/**
	 * The serialVersionUID.
	 */
	private static final long serialVersionUID = 3585858950258340583L;

	/** The date of birth of the account holder. Must be in the past. */
	@Column(columnDefinition = "DATE", length = 10, nullable = false)
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
	@Past(message = "The date of birth must be in the past.")
	private LocalDate dateOfBirth;

	/** The nationality of the account holder. */
	@Column(length = 30, nullable = false)
	@Length(min = 1, max = 30)
	@NotBlank(message = "The nationality cannot be blank")
	private String nationality;

	@Column(name = "country_id_number", nullable = false)
	@NotBlank(message = "The ID cannot be blank")
	private String countryIDNumber;

	/** The account holder's affiliation with his mother by name. */
	@Column(nullable = false)
	@NotBlank(message = "The filiation cannot be blank")
	private String filiation;

	/** The place of birth of the account holder. */
	@Column(nullable = false)
	@NotBlank(message = "The place of birth cannot be blank")
	private String placeOfBirth;

	/**
	 * (Optional) The first security question to confirm the identity of an account
	 * holder.
	 */
	@Column(name = "security_question_one_id", nullable = false)
	private Long securityQuestionOneId;

	/**
	 * 
	 */
	@Column(nullable = false)
	@JsonIgnore
	@NotBlank(message = "The answer cannot be blank")
	private String answerOne;

	public SecurityInfo() {
	}

	public LocalDate getDateOfBirth() {
		return dateOfBirth;
	}

	public void setDateOfBirth(LocalDate dateOfBirth) {
		this.dateOfBirth = dateOfBirth;
	}

	public String getNationality() {
		return nationality;
	}

	public void setNationality(String nationality) {
		this.nationality = nationality;
	}

	public String getCountryIDNumber() {
		return countryIDNumber;
	}

	public void setCountryIDNumber(String countryIDNumber) {
		this.countryIDNumber = countryIDNumber;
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

	public Long getSecurityQuestionOneId() {
		return securityQuestionOneId;
	}

	public void setSecurityQuestionOneId(Long securityQuestionOneId) {
		this.securityQuestionOneId = securityQuestionOneId;
	}

	public String getAnswerOne() {
		return answerOne;
	}

	public void setAnswerOne(String answerOne) {
		this.answerOne = answerOne;
	}

}
