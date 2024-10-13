package com.whereslist.api.categoryDivision;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.whereslist.api.categorySection.Section;
import com.whereslist.api.text.entity.Text;
import jakarta.persistence.*;
import lombok.*;

/**
 * The division of a category.
 *
 * @author Pedro Lucas
 * @since 1.0
 */
@Entity
@Table(name = "divisions")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = {"id", "name"})
public final class Division {

    /**
     * The unique identifier of the division.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The name of the division.
     */
    @Getter(AccessLevel.NONE)
    private String name;

    /**
     * The text of the division.
     */
    @JsonIgnore
    @OneToOne(cascade = CascadeType.PERSIST, fetch = FetchType.EAGER)
    private Text text;

    /**
     * The section of the division.
     */
    @OneToOne(cascade = CascadeType.PERSIST, fetch = FetchType.LAZY, optional = false, orphanRemoval = true)
    @JoinColumn(name = "section_id")
    private Section section;

    public String getName() {
        return this.text.getTextTranslated(name);
    }

}
