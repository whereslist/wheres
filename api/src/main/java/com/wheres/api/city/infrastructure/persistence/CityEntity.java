package com.wheres.api.city.infrastructure.persistence;

import com.wheres.api.state.infrastructure.persistence.StateEntity;
import com.wheres.api.text.infrastructure.persistence.TextEntity;
import com.wheres.api.timezone.infrastructure.persistence.TimeZoneEntity;
import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.*;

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
@ToString(of = {"id"})
public class CityEntity {

    /**
     * The unique identifier of the state.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The text.
     */
    @OneToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL, orphanRemoval = true, optional = false)
    @JoinColumn(name = "text_id", nullable = false)
    @Valid
    private TextEntity textEntity;

    @ManyToOne(optional = false)
    @JoinColumn(name = "time_zone_id")
    @NotNull
    @Valid
    private TimeZoneEntity timeZoneEntity;

    /**
     * The state of the city.
     */
    @ManyToOne(optional = false)
    @JoinColumn(name = "state_id", nullable = false)
    @NotNull(message = "The state cannot be null")
    @Valid
    private StateEntity stateEntity;

}
