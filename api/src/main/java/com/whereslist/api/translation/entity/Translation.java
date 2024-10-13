package com.whereslist.api.translation.entity;

import com.whereslist.api.language.entity.Language;
import com.whereslist.api.text.entity.Text;
import jakarta.persistence.*;
import lombok.*;

/**
 * Represents a translation of a text.
 * 
 * @since 1.0
 * @author Pedro Lucas
 */
@Entity
@Table(name = "translations")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = {"id", "name"})
public final class Translation {

	/** The unique identifier of the translation. */
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	/** The text to be translated. */
	@ManyToOne(cascade = CascadeType.PERSIST, fetch = FetchType.EAGER)
	@JoinColumn(name = "text_id")
	private Text text;

	/** The translation of a text. */
	private String name;

	/** The language of the translation. */
	@OneToOne(cascade = CascadeType.PERSIST, fetch = FetchType.EAGER)
	@JoinColumn(name = "language_id")
	private Language language;

}
