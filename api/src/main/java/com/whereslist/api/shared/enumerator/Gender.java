package com.whereslist.api.shared.enumerator;

/**
 * Represents the gender of the account holder.
 * 
 * @since 1.0
 * @author Pedro Lucas
 */
public enum Gender {
	/**
	 * Used to represent the zero value of the enumerator or that the gender has not
	 * yet been informed.
	 */
	NOT_INFORMED("N"),
	/**
	 * Represents the male gender.
	 */
	MALE("M"),
	/**
	 * Represents the female gender.
	 */
	FEMALE("F");

	private final String value;

	Gender(String value) {
		this.value = value;
	}

	public String getValue() {
		return value;
	}

	public int getOrdinal() {
		return ordinal();
	}

	public static Gender convertValue(String value) {
		if (value == null) {
			return null;
		}
		return switch (value) {
		case "N" -> Gender.NOT_INFORMED;
		case "M" -> Gender.MALE;
		case "F" -> Gender.FEMALE;
		default -> throw new IllegalArgumentException("Invalid gender:" + value);
		};
	}

}
