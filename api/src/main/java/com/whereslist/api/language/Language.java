package com.whereslist.api.language;

import org.hibernate.validator.constraints.Length;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotEmpty;

/**
 * Represents all languages supported by the application. Each language is
 * assigned a two-letter abbreviation (ISO 639-1).
 * 
 * @since 1.0
 * @author Pedro Lucas
 */
@Entity
@Table(name = "languages")
public final class Language {

	/** The language code in accordance with ISO 639-1, e.g. "en" is English. */
	@Column(length = 2, name = "language_id", nullable = false)
	@Id
	@Length(min = 2, max = 2)
	@NotEmpty(message = "The language code cannot be empty")
	private String languageCode;

	/** The language name. */
	@Column(length = 60, nullable = false)
	@Length(min = 1, max = 60)
	@NotEmpty(message = "The language name cannot be empty")
	private String languageName;

	public Language() {
	}

	public Language(String languageCode, String languageName) {
		this.languageCode = languageCode;
		this.languageName = languageName;
	}

	public String getLanguageCode() {
		return languageCode;
	}

	public void setLanguageCode(String languageCode) {
		this.languageCode = languageCode;
	}

	public String getLanguageName() {
		return languageName;
	}

	public void setLanguageName(String languageName) {
		this.languageName = languageName;
	}

}
