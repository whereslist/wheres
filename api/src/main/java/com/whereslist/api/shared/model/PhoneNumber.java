package com.whereslist.api.shared.model;

import org.hibernate.validator.constraints.Length;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotBlank;

/**
 * The phone number in the international format E.164. Can be null.
 * 
 * @since 1.0
 * @author Pedro Lucas
 */
@Embeddable
public final class PhoneNumber {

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
	private String number;

	/**
	 * Constructs a PhoneNumber without arguments.
	 */
	public PhoneNumber() {
	}

	public PhoneNumber(String countryCode, String number) {
		this.countryCode = countryCode;
		this.number = number;
	}

	/**
	 * Get the full country code with the plus sign.
	 *
	 * @return The full countryCode.
	 */
	public String getCountryCode() {
		return PLUS_SIGN + countryCode;
	}

	public void setCountryCode(String countryCode) {
		this.countryCode = countryCode;
	}

	public String getNumber() {
		return number;
	}

	public void setNumber(String number) {
		this.number = number;
	}

	public static String getPlusSign() {
		return PLUS_SIGN;
	}

}
