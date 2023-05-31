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
 * The group of an category.
 * 
 * @since 1.0
 * @author Pedro Lucas
 *
 */
@Entity
public final class GroupCategory {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private String name;

	@OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY, optional = false, orphanRemoval = true)
	@JoinColumn(name = "classe_id")
    private ClassCategory classe;

	public GroupCategory() {
	}

	public GroupCategory(Long id, String name, ClassCategory classe) {
		this.id = id;
		this.name = name;
		this.classe = classe;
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

	public ClassCategory getClasse() {
		return classe;
	}

	public void setClasse(ClassCategory classe) {
		this.classe = classe;
	}

}
