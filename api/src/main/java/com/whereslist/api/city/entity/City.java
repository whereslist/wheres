package com.whereslist.api.city.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.whereslist.api.state.entity.State;
import com.whereslist.api.text.entity.Text;
import com.whereslist.api.timezone.entity.TimeZone;
import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.hibernate.validator.constraints.Length;

/**
 * The city where a resource is located.
 *
 * @author Pedro Lucas
 * @since 1.0
 */
@Entity
@Table(name = "cities")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = {"id", "name"})
public final class City {

    /**
     * The unique identifier of the state.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The name of the city.
     */
    @Column(length = 60, nullable = false)
    @Length(min = 1, max = 60)
    @NotBlank(message = "The city cannot be empty")
    @Getter(AccessLevel.NONE)
    private String name;

    /** The text. */
    @JsonIgnore
    @OneToOne(cascade = CascadeType.PERSIST)
    private Text text;

    @JsonIgnore
    @ManyToOne(cascade = CascadeType.PERSIST, optional = false)
    @NotNull
    @Valid
    private TimeZone timeZone;

    /**
     * The state of the city.
     */
    @ManyToOne(cascade = CascadeType.PERSIST, optional = false)
    @NotNull(message = "The state cannot be null")
    @Valid
    private State state;

    public String getName() {
        return this.text.getTextTranslated(name);
    }

}
