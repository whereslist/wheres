package com.whereslist.api.state;

import org.hibernate.validator.constraints.Length;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.whereslist.api.country.Country;
import com.whereslist.api.text.Text;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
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

	/** The name of the state. */
	@Column(length = 30, nullable = false)
	@Length(min = 1, max = 30)
	@NotBlank(message = "The state cannot be blank")
	private String name;

	@JsonIgnore
	private int initialPostalCodeRange;

	@JsonIgnore
	private int finalPostalCodeRange;

	/** */
	@JsonIgnore
	@OneToOne(cascade = CascadeType.PERSIST)
	private Text text;

	/** The country of the state. */
	@ManyToOne(cascade = CascadeType.PERSIST, optional = false)
	@NotNull(message = "The country cannot be null")
	@Valid
	private Country country;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getName() {
		return this.text.getTextTranslated(name);
	}

	public void setName(String name) {
		this.name = name;
	}

	public int getInitialPostalCodeRange() {
		return initialPostalCodeRange;
	}

	public void setInitialPostalCodeRange(int initialPostalCodeRange) {
		this.initialPostalCodeRange = initialPostalCodeRange;
	}

	public int getFinalPostalCodeRange() {
		return finalPostalCodeRange;
	}

	public void setFinalPostalCodeRange(int finalPostalCodeRange) {
		this.finalPostalCodeRange = finalPostalCodeRange;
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
