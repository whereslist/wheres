package com.whereslist.api.alias;

import java.io.Serializable;

import org.hibernate.validator.constraints.Length;

import com.whereslist.api.shared.enumerator.AliasType;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/**
 * Represents an identifier for a public place, person etc.
 *
 * @since 1.0
 * @author Pedro Lucas
 */
@Entity
@Table(name = "aliases", uniqueConstraints = { @UniqueConstraint(columnNames = { "aliasName" }) })
public final class Alias implements Serializable {

	/** The serialVersionUID. */
	private static final long serialVersionUID = -5274739887916532731L;

	/** The unique identifier for the alias. */
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	/** The ampersand symbol of an account. */
	private static final String AMPERSAND = "&";

	/** The alias name. */
	@Column(length = 23, nullable = false, unique = true)
	@Length(min = 1, max = 23)
	@NotBlank(message = "The alias name cannot be blank")
	@Pattern(regexp = "^[\\p{L}\\p{N}]+$", message = "The alias name must contain only letters and numbers")
	private String aliasName;

	/** The alias type (if is a place, person, event). */
	@Column(name = "alias_type", nullable = false)
	@Enumerated(EnumType.ORDINAL)
	private AliasType aliasType;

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

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public static String getAmpersand() {
		return AMPERSAND;
	}

	public String getAliasName() {
		return aliasName;
	}

	public void setAliasName(String aliasName) {
		this.aliasName = aliasName;
	}

	public AliasType getAliasType() {
		return aliasType;
	}

	public void setAliasType(AliasType aliasType) {
		this.aliasType = aliasType;
	}

}
