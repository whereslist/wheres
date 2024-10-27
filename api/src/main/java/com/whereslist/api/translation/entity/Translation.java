package com.whereslist.api.translation.entity;

import com.whereslist.api.language.entity.Language;
import com.whereslist.api.text.entity.Text;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.io.Serial;
import java.io.Serializable;

/**
 * Represents a translation of a text.
 *
 * @author Pedro Lucas
 * @since 1.0
 */
@Entity
@Table(name = "translations")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = {"id", "name"})
public final class Translation implements Serializable {

    @Serial
    private static final long serialVersionUID = -7104782830191603009L;

    /**
     * The unique identifier of the translation.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The text to be translated.
     */
    @ManyToOne(cascade = CascadeType.PERSIST, fetch = FetchType.EAGER)
    @JoinColumn(name = "text_id")
    private Text text;

    /**
     * The translation of a text.
     */
    private String name;

    /**
     * The language of the translation.
     */
    @ManyToOne(cascade = CascadeType.PERSIST, fetch = FetchType.EAGER)
    @JoinColumn(name = "language_id")
    private Language language;

}
