package com.whereslist.api.category.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.whereslist.api.categoryDivision.Division;
import com.whereslist.api.place.entity.Place;
import com.whereslist.api.text.entity.Text;
import jakarta.persistence.*;
import jakarta.validation.Valid;
import lombok.*;

import java.util.List;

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
public final class
Category {

    /**
     * The unique identifier of the category.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The name of the category.
     */
    @Getter(AccessLevel.NONE)
    private String name;

    /**
     * The text of the category.
     */
    @JsonIgnore
    @OneToOne(cascade = CascadeType.PERSIST, fetch = FetchType.EAGER)
    @Valid
    private Text text;

    /**
     * The establishments of the category.
     */
    @JsonIgnore
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "category", fetch = FetchType.LAZY, orphanRemoval = true)
    private List<Place> places;

    /**
     * The division of the category.
     */
    @JoinColumn(name = "division_id")
    @OneToOne(cascade = CascadeType.PERSIST, fetch = FetchType.LAZY, optional = false, orphanRemoval = true)
    @Valid
    private Division division;

    public String getName() {
        return this.text.getTextTranslated(name);
    }

}
