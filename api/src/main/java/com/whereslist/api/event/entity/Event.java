package com.whereslist.api.event.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.whereslist.api.account.entity.Account;
import com.whereslist.api.alias.entity.Alias;
import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.hibernate.validator.constraints.Length;

@Entity
@Table(name = "events")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = {"id", "name"})
public final class Event {

    /**
     * The unique identifier of the event.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The account of the event.
     */
    @JsonIgnore
    @NotNull(message = "The account cannot be null")
    @OneToOne
    @Valid
    private Account account;

    /**
     * The alias of the event.
     */
    @OneToOne
    private Alias alias;

    /**
     * The name of the event.
     */
    @Column(length = 60, nullable = false)
    @Length(min = 1, max = 60)
    @NotBlank(message = "The name cannot be blank")
    private String name;

    /**
     * (Optional) The optional description of the event.
     */
    @Column(length = 120)
    @Length(max = 120)
    private String description;

}
