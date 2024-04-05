package com.whereslist.api.state;

import org.hibernate.validator.constraints.Length;
import org.springframework.context.i18n.LocaleContextHolder;

import com.whereslist.api.country.Country;
import com.whereslist.api.text.Text;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

/**
 * The state where a resource is located.
 * 
 * @since 1.0
 * @author Pedro Lucas
 */
@Entity
@Table(name = "states")
public final class State {

	/** The unique identifier of the state. */
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	/** The state where the establishment is located. */
	@Column(length = 30, nullable = false)
	@Length(min = 1, max = 30)
	//@NotEmpty(message = "The state cannot be empty")
	private String name;

	/** */
	@JoinColumn(name = "text_id")
	@OneToOne(cascade = CascadeType.PERSIST, fetch = FetchType.EAGER)
	private Text text;

	/** */
	@ManyToOne(cascade = CascadeType.PERSIST, fetch = FetchType.EAGER, optional = false) /* remover cascade */
	//@NotNull(message = "The country cannot be null")
	@Valid
	private Country country;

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

	public Country getCountry() {
		return country;
	}

	public void setCountry(Country country) {
		this.country = country;
	}

}
