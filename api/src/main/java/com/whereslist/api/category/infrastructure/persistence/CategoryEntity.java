package com.whereslist.api.category.infrastructure.persistence;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.whereslist.api.sectionCategory.infrastructure.persistence.SectionCategoryEntity;
import com.whereslist.api.translation.infrastructure.persistence.TextEntity;
import jakarta.persistence.*;
import jakarta.validation.Valid;
import lombok.*;

/**
 * The category of the resource, with section, division, group and a specific
 * class.
 *
 * @author Pedro Lucas
 * @since 1.0
 */
@Entity
@Table(name = "categories")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = {"id", "name"})
public final class CategoryEntity {

    /**
     * The unique identifier of the category.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The name of the category.
     */
    private String name;

    /**
     * The text of the category.
     */
    @JsonIgnore
    @OneToOne(fetch = FetchType.EAGER)
    @Valid
    private TextEntity textEntity;

    /**
     * The section of the category.
     */
    @JoinColumn(name = "section_category_id")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @Valid
    private SectionCategoryEntity sectionCategoryEntity;
}
