package com.whereslist.api.addressType;

import org.hibernate.validator.constraints.Length;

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
 * The type of an address, e.g., street, avenue.
 * 
 * @since 1.0
 * @author Pedro Lucas
 */
@Entity
@Table(name = "address_types")
public class AddressType {

	/** The unique identifier of the address type. */
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	/** The type of the address, e.g., street, avenue. */
	@Column(length = 20, nullable = false)
	@Length(min = 1, max = 20)
	@NotBlank(message = "The type of the address cannot be empty")
	private String name;
	
	@OneToOne(cascade = CascadeType.PERSIST)
	private Text text;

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

	public Text getText() {
		return text;
	}

	public void setText(Text text) {
		this.text = text;
	}

}
