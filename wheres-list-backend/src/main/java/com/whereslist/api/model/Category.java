package com.whereslist.api.model;

import java.util.List;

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

	@OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY, mappedBy = "category", orphanRemoval = true)
	@JsonIgnore
	private List<Establishment> establishments;

	@OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY, optional = false, orphanRemoval = true)
	@JoinColumn(name = "section_id")
	private SectionCategory section;

	public Category() {

	}

	public Category(Long id, List<Establishment> establishments, SectionCategory section) {
		this.id = id;
		this.establishments = establishments;
		this.section = section;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public List<Establishment> getEstablishments() {
		return establishments;
	}

	public void setEstablishments(List<Establishment> establishments) {
		this.establishments = establishments;
	}

	public SectionCategory getSection() {
		return section;
	}

	public void setSection(SectionCategory section) {
		this.section = section;
	}

}
