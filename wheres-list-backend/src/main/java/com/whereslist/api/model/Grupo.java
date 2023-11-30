package com.whereslist.api.model;

import org.springframework.context.i18n.LocaleContextHolder;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

/**
 * The group of an category.
 * 
 * @since 1.0
 * @author Pedro Lucas
 *
 */
@Entity
@Table(name = "grupos")
public final class Grupo {

	/** The unique identifier of the group. */
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	/** The name of the group. */
	private String name;

	/** The text of the group. */
	@JoinColumn(name = "text_id")
	@OneToOne(cascade = CascadeType.PERSIST, fetch = FetchType.EAGER)
	private Text text;

	/** The division of the group. */
	@OneToOne(cascade = CascadeType.PERSIST, fetch = FetchType.LAZY, optional = false, orphanRemoval = true)
	@JoinColumn(name = "division_id")
	private Division division;

	public Grupo() {
	}

	public Grupo(Long id, String name, Text text, Division division) {
		this.id = id;
		this.name = name;
		this.text = text;
		this.division = division;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getName() {
		String lang = LocaleContextHolder.getLocale().getLanguage();
		if (lang.equals("en")) {
			return name;
		}
		String translation = this.text.getTextTranslated(lang);

		if (translation != null) {
			return translation;
		}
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

	public Division getDivision() {
		return division;
	}

	public void setDivision(Division division) {
		this.division = division;
	}

}
