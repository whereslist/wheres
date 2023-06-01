package com.whereslist.api.model;

import java.util.ResourceBundle;

/**
 * Represents the status of open or closed of an establishment. Can be null.
 * 
 * @since 1.0
 * @author Pedro Lucas
 */
public enum Status {
	/*
	 * Represents the "open" status.
	 */
	OPEN("open"),
	/*
	 * Represents the "closed" status.
	 */
	CLOSED("closed"),
	/*
	 * Represents the "opens soon" status.
	 */
	OPENS_SOON("opens_soon"),
	/*
	 * Represents the "closes soon" status.
	 */
	CLOSES_SOON("closes_soon"),
	/*
	 * Represents the "temporarily closed" status.
	 */
	TEMPORARILY_CLOSED("temporarily_closed");

	private final String key;
	private static ResourceBundle bundle = ResourceBundle.getBundle("status");

	private Status(String key) {
		this.key = key;
	}

	public String getDescription() {
		return bundle.getString(key);
	}
}