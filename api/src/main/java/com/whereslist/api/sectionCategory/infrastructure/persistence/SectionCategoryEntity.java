package com.whereslist.api.sectionCategory.infrastructure.persistence;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.whereslist.api.translation.infrastructure.persistence.TextEntity;
import jakarta.persistence.*;
import lombok.*;

/**
 * The section of a category.
 *
 * @author Pedro Lucas
 * @since 1.0
 */
@Entity
@Table(name = "section_categories")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = {"id", "name"})
public final class SectionCategoryEntity {

    /**
     * The unique identifier of the section.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The name of the section.
     */
    private String name;

    /**
     * The text of the section.
     */
    @JsonIgnore
    @OneToOne
    private TextEntity textEntity;


}
