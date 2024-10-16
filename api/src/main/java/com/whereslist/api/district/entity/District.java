package com.whereslist.api.district.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.whereslist.api.city.entity.City;
import com.whereslist.api.text.entity.Text;
import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.hibernate.validator.constraints.Length;

/**
 * The district where a resource is located.
 *
 * @author Pedro Lucas
 * @since 1.0
 */
@Entity
@Table(name = "districts")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = {"id", "name"})
public final class District {

    /**
     * The unique identifier of the district.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * (Optional) The name of the district.
     */
    @Column(length = 60)
    @Length(min = 1, max = 60)
    @NotBlank(message = "The city cannot be empty")
    @Getter(AccessLevel.NONE)
    private String name;

    /**
     * The text.
     */
    @JsonIgnore
    @OneToOne(cascade = CascadeType.PERSIST)
    private Text text;

    /**
     * The city of the district.
     */
    @ManyToOne(cascade = CascadeType.PERSIST, optional = false)
    @NotNull(message = "The city cannot be null")
    @Valid
    private City city;

    public String getName() {
        return this.text.getTextTranslated(name);
    }

}
