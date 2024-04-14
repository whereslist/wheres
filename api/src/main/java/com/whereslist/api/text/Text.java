package com.whereslist.api.text;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.whereslist.api.translation.Translation;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

/**
 *
 * 
 * @since 1.0
 * @author Pedro Lucas
 */
@Entity
@Table(name = "texts")
public final class Text implements Serializable {

	private static final long serialVersionUID = 701250980332247154L;

	/** The unique identifier of the text. */
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	/** The translations of the text. */
	@JsonIgnore
	@OneToMany(cascade = CascadeType.ALL, mappedBy = "text", fetch = FetchType.LAZY, orphanRemoval = true)
	private List<Translation> translations = new ArrayList<>();

	public Text() {
	}

	public Text(Long id, List<Translation> translations) {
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
