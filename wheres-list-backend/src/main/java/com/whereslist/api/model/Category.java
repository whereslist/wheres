package com.whereslist.api.model;

import java.util.List;

import org.springframework.context.i18n.LocaleContextHolder;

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
import jakarta.validation.Valid;

/**
 * The category of the establishment, with section, division, group and a
 * specific class.
 * 
 * @since 1.0
 * @author Pedro Lucas
 */
@Entity
public final class Category {

	/** The unique identifier of the category. */
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private String name;

	/** The text of the category. */
	@JoinColumn(name = "text_id")
	@OneToOne(cascade = CascadeType.PERSIST, fetch = FetchType.EAGER)
	@Valid
	private Text text;

	/** The establishments of the category. */
	@JsonIgnore
	@OneToMany(cascade = CascadeType.ALL, mappedBy = "category", fetch = FetchType.LAZY, orphanRemoval = true)
	private List<Establishment> establishments;

	/** The class of the category. */
	@JoinColumn(name = "classe_id")
	@OneToOne(cascade = CascadeType.PERSIST, fetch = FetchType.LAZY, optional = false, orphanRemoval = true)
	@Valid
	private Classe classe;

	public Category() {

	}

	public Category(Long id, String name, Text text, List<Establishment> establishments, Classe classe) {
		this.id = id;
		this.name = name;
		this.text = text;
		this.establishments = establishments;
		this.classe = classe;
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

	public List<Establishment> getEstablishments() {
		return establishments;
	}

	public void setEstablishments(List<Establishment> establishments) {
		this.establishments = establishments;
	}

	public Classe getClasse() {
		return classe;
	}

	public void setClasse(Classe classe) {
		this.classe = classe;
	}

}
