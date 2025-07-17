package com.whereslist.api.city.infrastructure.persistence;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.whereslist.api.state.infrastructure.persistence.StateEntity;
import com.whereslist.api.timezone.entity.TimeZone;
import com.whereslist.api.translation.infrastructure.persistence.TextEntity;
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
public final class CityEntity {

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
    private String name;

    /**
     * The text.
     */
    @JsonIgnore
    @OneToOne
    private TextEntity textEntity;

    @JsonIgnore
    @ManyToOne(optional = false)
    @NotNull
    @Valid
    private TimeZone timeZone;

    /**
     * The state of the city.
     */
    @ManyToOne(optional = false)
    @NotNull(message = "The state cannot be null")
    @Valid
    private StateEntity stateEntity;

}
