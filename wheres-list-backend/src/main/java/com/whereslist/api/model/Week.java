package com.whereslist.api.model;

import java.util.ResourceBundle;

/**
 * An enumeration representing the days of the week.
 * 
 * @since 1.0
 * @author Pedro Lucas
 */
public enum Week {
	ETERNITY(""),
	SUNDAY("sunday"),
	MONDAY("monday"),
	TUESDAY("tuesday"),
	WEDNESDAY("wednesday"),
	THURSDAY("thursday"),
	FRIDAY("friday"),
	SATURDAY("saturday");

	private String key;
	private static ResourceBundle bundle = ResourceBundle.getBundle("days");
	
	private Week(String key) {
		this.key = key;
	}
	
	public int getValue() {
	    return ordinal() + 1;
	}

	public String getDescription() {
		return bundle.getString(key);
	}
}
