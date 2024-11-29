package com.whereslist.api.categorySection.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.whereslist.api.text.entity.Text;
import jakarta.persistence.*;
import lombok.*;

/**
 * The section of a category.
 *
 * @author Pedro Lucas
 * @since 1.0
 */
@Entity
@Table(name = "category_sections")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = {"id", "name"})
public final class CategorySection {

    /**
     * The unique identifier of the section.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The name of the section.
     */
    @Getter(AccessLevel.NONE)
    private String name;

    /**
     * The text of the section.
     */
    @JsonIgnore
    @OneToOne(cascade = CascadeType.PERSIST)
    private Text text;

    public String getName() {
        return this.text.getTextTranslated(name);
    }

}
