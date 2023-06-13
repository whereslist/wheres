package com.whereslist.api.model;

import org.hibernate.validator.constraints.Length;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotBlank;

/**
 * The phone number of the establishment in the international format E.164. Can
 * be null.
 * 
 * @since 1.0
 * @author Pedro Lucas
 */
@Embeddable
public class PhoneNumber {

	/** The plus sign of the country code. */
	private static final String PLUS_SIGN = "+";

	/** The country code of the number. */
	@Column(length = 5)
	@Length(min = 1, max = 5)
	@NotBlank(message = "The country code cannot be blank")
	private String countryCode;

	/** The phone number to call, including the area code. */
	@Column(length = 15)
	@Length(min = 1, max = 15)
	@NotBlank(message = "The phone number cannot be blank")
	private String phoneNumber;

	/**
	 * Constructs a PhoneNumber with arguments.
	 */
	public PhoneNumber() {
	}

	public PhoneNumber(String countryCode, String phoneNumber) {
		this.countryCode = countryCode;
		this.phoneNumber = phoneNumber;
	}

	public String getCountryCode() {
		return countryCode;
	}

	public void setCountryCode(String countryCode) {
		this.countryCode = PLUS_SIGN + countryCode;
	}

	public String getPhoneNumber() {
		return phoneNumber;
	}

	public void setPhoneNumber(String phoneNumber) {
		this.phoneNumber = phoneNumber;
	}

	public static String getPlusSign() {
		return PLUS_SIGN;
	}

}
