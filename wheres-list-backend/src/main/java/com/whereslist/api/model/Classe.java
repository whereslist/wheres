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
 * The class of an category.
 * 
 * @since 1.0
 * @author Pedro Lucas
 *
 */
@Entity
@Table(name = "classes")
public final class Classe {

	/** The unique identifier of the class. */
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	/** The name of the class. */
	private String name;

	/** The text of the class. */
	@JoinColumn(name = "text_id")
	@OneToOne(cascade = CascadeType.PERSIST, fetch = FetchType.EAGER)
	private Text text;

	/** The group of the class. */
	@OneToOne(cascade = CascadeType.PERSIST, fetch = FetchType.LAZY, optional = false, orphanRemoval = true)
	@JoinColumn(name = "group_id")
	private Grupo group;

	public Classe() {
	}

	public Classe(String name, Text text, Grupo group) {
		this.name = name;
		this.text = text;
		this.group = group;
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

	public Grupo getGroup() {
		return group;
	}

	public void setGroup(Grupo group) {
		this.group = group;
	}

}
