package com.whereslist.api.shared.model;

import java.io.Serializable;

import org.hibernate.validator.constraints.Length;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/**
 * Represents an identifier for an public account using the ampersand symbol and
 * the nickname.
 *
 * @since 1.0
 * @author Pedro Lucas
 */
@Embeddable
public final class Alias implements Serializable {
	
	/** The serialVersionUID. */
	private static final long serialVersionUID = -5274739887916532731L;

	/** The ampersand symbol of an account. */
	private static final String AMPERSAND = "&";

	/** The alias name of an account. */
	@Column(length = 23)
	@Length(min = 1, max = 23)
	@NotBlank(message = "The alias name cannot be blank")
	@Pattern(regexp = "^[\\p{L}\\p{N}]+$", message = "The alias name must contain only letters and numbers")
	private String aliasName;

	/**
	 * Constructs a Alias without arguments.
	 */
	public Alias() {
	}

	/**
	 * Constructs a Alias with the alias name parameter.
	 *
	 * @param name The alias name to set.
	 */
	public Alias(String aliasName) {
		this.aliasName = aliasName;
	}

	/**
	 * Get the full alias name with the ampersand symbol.
	 *
	 * @return The full alias name.
	 */
	public String getAliasName() {
		return AMPERSAND + aliasName;
	}

	public void setAliasName(String aliasName) {
		this.aliasName = aliasName;
	}

	public static String getAmpersand() {
		return AMPERSAND;
	}

}
