package com.whereslist.api.country;

import org.hibernate.validator.constraints.Length;
import org.springframework.context.i18n.LocaleContextHolder;

import com.whereslist.api.text.Text;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;

/**
 * The country where a resource is located.
 * 
 * @since 1.0
 * @author Pedro Lucas
 */
@Entity
@Table(name = "countries")
public final class Country {

	/** The unique identifier of the country. */
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	/** The name of the country. */
	@Column(length = 30, nullable = false)
	@Length(min = 1, max = 30)
	@NotBlank(message = "The country name cannot be empty")
	private String name;

	@OneToOne(cascade = CascadeType.PERSIST)
	private Text text;

	public Country() {
	}

	public Country(Long id, String name, Text text) {
		this.id = id;
		this.name = name;
		this.text = text;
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

}
