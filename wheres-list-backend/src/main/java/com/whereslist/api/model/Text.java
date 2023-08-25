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
import jakarta.persistence.OneToMany;

@Entity
public class Text {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	/** The translations of the text. */
	@JsonIgnore
	@OneToMany(cascade = CascadeType.ALL, mappedBy = "text", fetch = FetchType.LAZY, orphanRemoval = true)
	private List<Translation> translations = new ArrayList<>();

	public Text() {
	}

	public Text(Long id, Language language, List<Translation> translations) {
		this.id = id;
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

	public List<Translation> getTranslations() {
		return translations;
	}

	public void setTranslations(List<Translation> translations) {
		this.translations = translations;
	}
}
