package com.whereslist.api.alias.infrastructure.persistence;

/**
 * Represents the alias type.
 * 
 * @since 1.0
 * @author Pedro Lucas
 */
public enum AliasType {
	/**
	 * Represents the alias of a place.
	 */
	PLACE("PL"),
	/**
	 * Represents the alias of a person.
	 */
	PERSON("PE"),
	/**
	 * Represents the alias of an event.
	 */
	EVENT("EV");

	private final String value;

	AliasType(String value) {
		this.value = value;
	}

	public String getValue() {
		return value;
	}

	public int getOrdinal() {
		return ordinal();
	}

	public static AliasType convertValue(String value) {
		if (value == null) {
			return null;
		}
		return switch (value) {
		case "PL" -> AliasType.PLACE;
		case "PE" -> AliasType.PERSON;
		case "EV" -> AliasType.EVENT;
		default -> throw new IllegalArgumentException("Invalid alias type:" + value);
		};
	}

}
