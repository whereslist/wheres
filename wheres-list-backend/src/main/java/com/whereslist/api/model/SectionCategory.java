package com.whereslist.api.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;

/**
 * The section of an category.
 * 
 * @since 1.0
 * @author Pedro Lucas
 *
 */
@Entity
public final class SectionCategory {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private String name;

	@OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY, optional = false, orphanRemoval = true)
	@JoinColumn(name = "division_id")
	private DivisionCategory division;

	public SectionCategory() {
	}

	public SectionCategory(Long id, String name, DivisionCategory division) {
		this.id = id;
		this.name = name;
		this.division = division;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public DivisionCategory getDivision() {
		return division;
	}

	public void setDivision(DivisionCategory division) {
		this.division = division;
	}

}
