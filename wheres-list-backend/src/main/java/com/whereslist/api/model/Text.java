package com.whereslist.api.model;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;

@Entity
public class Text {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@JoinColumn(name = "language_id")
	@JsonIgnore
	@OneToOne(cascade = CascadeType.PERSIST, fetch = FetchType.EAGER)
	private Language language;

	/** The translations of the text. */
	@JsonIgnore
	@OneToMany(cascade = CascadeType.ALL, mappedBy = "text", fetch = FetchType.LAZY, orphanRemoval = true)
	private List<Translation> translations = new ArrayList<>();

	public Text() {
	}

	public Text(Long id, Language language, List<Translation> translations) {
		this.id = id;
		this.language = language;
		this.translations = translations;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getTextTranslated(String languageCode) {
		for (Translation translation : this.translations) {
			if (translation.getLanguage().getLanguageCode().equals(languageCode)) {
				return translation.getName();
			}
		}
		return null;
	}

	public Language getLanguage() {
		return language;
	}

	public void setLanguage(Language language) {
		this.language = language;
	}

	public List<Translation> getTranslations() {
		return translations;
	}

	public void setTranslations(List<Translation> translations) {
		this.translations = translations;
	}
}
