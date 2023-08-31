package com.whereslist.api.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;

/**
*
* 
* @since 1.0
* @author Pedro Lucas
*/
@Entity
public final class Translation {

	/** The unique identifier of the translation. */
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	/** The text to be translated. */
	@ManyToOne(cascade = CascadeType.PERSIST, fetch = FetchType.EAGER)
	@JoinColumn(name = "text_id")
	private Text text;

	/** The translation of a text. */
	private String name;

	/** The language of the translation. */
	@OneToOne(cascade = CascadeType.PERSIST, fetch = FetchType.EAGER)
	@JoinColumn(name = "language_id")
	private Language language;

	public Translation() {
	}

	public Translation(Long id, Text text, String name, Language language) {
		this.id = id;
		this.text = text;
		this.name = name;
		this.language = language;
	}

	public Translation(Text text, String name, Language language) {
		this.text = text;
		this.name = name;
		this.language = language;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public Text getText() {
		return text;
	}

	public void setText(Text text) {
		this.text = text;
	}

	public Language getLanguage() {
		return language;
	}

	public void setLanguage(Language language) {
		this.language = language;
	}

}
