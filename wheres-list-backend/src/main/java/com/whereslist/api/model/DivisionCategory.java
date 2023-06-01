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
 * The division of an category.
 * 
 * @since 1.0
 * @author Pedro Lucas
 *
 */
@Entity
public final class DivisionCategory {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private String name;

	@OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY, optional = false, orphanRemoval = true)
	@JoinColumn(name = "group_id")
	private GroupCategory group;

	public DivisionCategory() {
	}

	public DivisionCategory(Long id, String name, GroupCategory group) {
		this.id = id;
		this.name = name;
		this.group = group;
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

	public GroupCategory getGroup() {
		return group;
	}

	public void setGroup(GroupCategory group) {
		this.group = group;
	}

}
