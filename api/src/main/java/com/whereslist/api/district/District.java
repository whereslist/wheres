package com.whereslist.api.district;

import org.hibernate.validator.constraints.Length;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.whereslist.api.city.City;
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
 * The district where a resource is located.
 * 
 * @since 1.0
 * @author Pedro Lucas
 */
@Entity
@Table(name = "districts")
public final class District {

	/** The unique identifier of the district. */
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	/** The name of the district. */
	@Column(length = 60, nullable = false)
	@Length(min = 1, max = 60)
	@NotBlank(message = "The city cannot be empty")
	private String name;

	/** The text. */
	@JsonIgnore
	@OneToOne(cascade = CascadeType.PERSIST)
	private Text text;

	/** The city of the district. */
	@ManyToOne(cascade = CascadeType.PERSIST, optional = false)
	@NotNull(message = "The city cannot be null")
	@Valid
	private City city;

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

	public Text getText() {
		return text;
	}

	public void setText(Text text) {
		this.text = text;
	}

	public City getCity() {
		return city;
	}

	public void setCity(City city) {
		this.city = city;
	}

}
