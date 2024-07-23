package com.whereslist.api.nationality;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.whereslist.api.text.Text;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotEmpty;
import lombok.*;
import org.hibernate.validator.constraints.Length;

import java.io.Serial;
import java.io.Serializable;

/**
 * Represents all nationalities supported by the application.
 * 
 * @since 1.0
 * @author Pedro Lucas
 */
@Entity
@Table(name = "nationalities")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = {"id", "name"})
public final class Nationality implements Serializable {
	
	@Serial
	private static final long serialVersionUID = 8808867193740301436L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(length = 60, nullable = false)
	@Length(min = 1, max = 60)
	@NotEmpty(message = "The nationality name cannot be empty")
	@Getter(AccessLevel.NONE)
	private String name;

	@JoinColumn(name = "text_id")
	@JsonIgnore
	@OneToOne(cascade = CascadeType.PERSIST, fetch = FetchType.EAGER)
	private Text text;

	public String getName() {
		return this.text.getTextTranslated(name);
	}

}
