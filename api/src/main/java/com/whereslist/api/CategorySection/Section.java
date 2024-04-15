package com.whereslist.api.CategorySection;

import org.springframework.context.i18n.LocaleContextHolder;

import com.whereslist.api.text.Text;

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
 * The section of an category.
 * 
 * @since 1.0
 * @author Pedro Lucas
 *
 */
@Entity
@Table(name = "sections")
public final class Section {

	/** The unique identifier of the section. */
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	/** The name of the section. */
	private String name;

	/** The text of the section. */
	@JoinColumn(name = "text_id")
	@OneToOne(cascade = CascadeType.PERSIST, fetch = FetchType.EAGER)
	private Text text;

	public Section() {
	}

	public Section(Long id, Text text, String name) {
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
