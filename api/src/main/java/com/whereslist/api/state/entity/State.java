package com.whereslist.api.state.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.whereslist.api.country.entity.Country;
import com.whereslist.api.text.entity.Text;
import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.hibernate.validator.constraints.Length;

/**
 * The state where a resource is located.
 * 
 * @since 1.0
 * @author Pedro Lucas
 */
@Entity
@Table(name = "states")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = {"id", "name"})
public final class State {

	/** The unique identifier of the state. */
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	/** The name of the state. */
	@Column(length = 30, nullable = false)
	@Length(min = 1, max = 30)
	@NotBlank(message = "The state cannot be blank")
	@Getter(AccessLevel.NONE)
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

	public String getName() {
		return this.text.getTextTranslated(name);
	}
}