package com.whereslist.api.shared.enumerator;

import java.util.ResourceBundle;

/**
 * Represents the status of open or closed of a resource.
 * 
 * @since 1.0
 * @author Pedro Lucas
 */
public enum OperationalStatus {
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

	private final String value;
	private static ResourceBundle bundle = ResourceBundle.getBundle("operational_status");

	private OperationalStatus(String value) {
		this.value = value;
	}

	public String getValue() {
		return value;
	}

	public String getDescription() {
		return bundle.getString(value);
	}

}