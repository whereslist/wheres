package com.whereslist.api.shared.enumerator;

import java.util.ResourceBundle;

/**
 * An enumeration representing the days of the week.
 * 
 * @since 1.0
 * @author Pedro Lucas
 */
public enum Week {
	/*
	 * Used only to represent the zero value of the enumerator.
	 */
	ETERNITY(""),
	/*
	 * Represents Sunday.
	 */
	SUNDAY("sunday"),
	/*
	 * Represents Monday.
	 */
	MONDAY("monday"),
	/*
	 * Represents Tuesday.
	 */
	TUESDAY("tuesday"),
	/*
	 * Represents Wednesday.
	 */
	WEDNESDAY("wednesday"),
	/*
	 * Represents Thursday.
	 */
	THURSDAY("thursday"),
	/*
	 * Represents Friday.
	 */
	FRIDAY("friday"),
	/*
	 * Represents Saturday.
	 */
	SATURDAY("saturday");

	private final String value;
	private static final ResourceBundle bundle = ResourceBundle.getBundle("days");

	Week(String value) {
		this.value = value;
	}

	public String getValue() {
		return value;
	}

	public int getWeek() {
		return ordinal();
	}

	public String getDescription() {
		return bundle.getString(value);
	}
}
