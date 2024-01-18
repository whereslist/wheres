package com.whereslist.api.model;

import org.hibernate.validator.constraints.Length;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/**
 * Represents an identifier for an account of a person or a place using the
 * ampersand symbol and the nickname.
 *
 * @since 1.0
 * @author Pedro Lucas
 */
@Embeddable
public final class Identifier {

	/** The ampersand symbol of an account. */
	private static final String AMPERSAND = "&";

	/** The alias name of an account. */
	@Column(length = 23, nullable = false, unique = true)
	@Length(min = 1, max = 23)
	@NotBlank(message = "The nickname cannot be blank")
	@Pattern(regexp = "^[\\p{L}\\p{N}]+$", message = "The nickname must contain only letters and numbers")
	private String alias;

	/**
	 * Constructs a Identifier without arguments.
	 */
	public Identifier() {
	}

	/**
	 * Constructs a Identifier with the alias parameter.
	 *
	 * @param alias The alias name to set.
	 */
	public Identifier(String alias) {
		this.alias = alias;
	}

	/**
	 * Get the full alias with the ampersand symbol.
	 *
	 * @return The full alias.
	 */
	public String getAlias() {
		return AMPERSAND + alias;
	}

	public void setAlias(String alias) {
		this.alias = alias;
	}

	public static String getAmpersand() {
		return AMPERSAND;
	}

}
