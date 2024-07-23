package com.whereslist.api.country;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.whereslist.api.text.Text;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;
import org.hibernate.validator.constraints.Length;

/**
 * The country where a resource is located.
 * 
 * @since 1.0
 * @author Pedro Lucas
 */
@Entity
@Table(name = "countries")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = {"id", "name"})
public final class Country {

	/** The unique identifier of the country. */
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	/** The name of the country. */
	@Column(length = 30, nullable = false)
	@Length(min = 1, max = 30)
	@NotBlank(message = "The country name cannot be empty")
	@Getter(AccessLevel.NONE)
	private String name;

	@JsonIgnore
	@OneToOne(cascade = CascadeType.PERSIST)
	private Text text;

	public String getName() {
		return this.text.getTextTranslated(name);
	}

}
