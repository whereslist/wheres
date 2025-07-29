package com.whereslist.api.shared.converter;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * Converter for a {@link java.time.LocalTime} object to {@link java.sql.Time} with format "HH:mm".
 */
@Converter(autoApply = true)
public class LocalTimeConverter implements AttributeConverter<LocalTime, String> {

	private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

	/**
	 * Converts a LocalTime object to a String formatted as "HH:mm".
	 * 
	 * @param localTime the LocalTime to convert
	 * @return the String formatted as "HH:mm" or null if the LocalTime is null
	 */
	@Override
	public String convertToDatabaseColumn(LocalTime localTime) {
		return localTime != null ? localTime.format(FORMATTER) : null;
	}

	/**
	 * Converts a String formatted as "HH:mm" to a LocalTime object.
	 * 
	 * @param dbData the String to convert
	 * @return the LocalTime object or null if the String is null
	 */
	@Override
	public LocalTime convertToEntityAttribute(String dbData) {
		return dbData != null ? LocalTime.parse(dbData, FORMATTER) : null;
	}
}