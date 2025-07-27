package com.wheres.api.category.infrastructure.persistence;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.wheres.api.sectionCategory.infrastructure.persistence.SectionCategoryEntity;
import com.wheres.api.text.infrastructure.persistence.TextEntity;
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
@ToString(of = {"id"})
public class CategoryEntity {

    /**
     * The unique identifier of the category.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The text of the category.
     */
    @JsonIgnore
    @OneToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL, orphanRemoval = true, optional = false)
    @JoinColumn(name = "text_id", nullable = false)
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
