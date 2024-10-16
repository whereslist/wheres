package com.whereslist.api.person.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.whereslist.api.account.entity.Account;
import com.whereslist.api.alias.entity.Alias;
import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import lombok.*;
import org.hibernate.validator.constraints.Length;
import org.hibernate.validator.constraints.URL;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;

@Entity
@Table(name = "persons")
@Getter
@Setter
@AllArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = {"id", "name"})
public final class Person implements Serializable {

    /**
     * The serialVersionUID.
     */
    @Serial
    private static final long serialVersionUID = -7743987892433662397L;

    /**
     * The unique identifier of the person account.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The account of the person.
     */
    @JsonIgnore
    @NotNull(message = "The account cannot be null")
    @OneToOne
    @Valid
    private Account account;

    /**
     * The alias of the person.
     */
    @OneToOne(cascade = CascadeType.ALL)
    private Alias alias;

    /**
     * The name of the person.
     */
    @Column(length = 60, nullable = false)
    @Length(min = 1, max = 60)
    @NotBlank(message = "The name cannot be blank")
    private String name;

    /**
     * (Optional) The photo of the place.
     */
    @Column(name = "photo_url")
    @URL(message = "The photo URL must be a valid URL")
    private String photoUrl;

    /**
     * (Optional) The optional description of the person.
     */
    @Column(length = 120)
    @Length(max = 120)
    private String description;

    /**
     * The date of creation of the person account. Must be in the past or present.
     */
    @Column(columnDefinition = "DATE", length = 10, nullable = false)
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    @PastOrPresent(message = "The date of creation must be in the past or present.")
    private LocalDate createdAt;

    /**
     * The date of expiration of the person account. The date is defined as six
     * years after the date of creation. Must be in the present or future.
     */
    @Column(columnDefinition = "DATE", length = 10, nullable = false)
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    @FutureOrPresent(message = "The date of expiration must be in the future or present.")
    private LocalDate expiresAt;

    public Person() {
        this.createdAt = LocalDate.now();
        this.expiresAt = LocalDate.now().plusYears(6);
    }

    public void renewExpirationDate() {
        LocalDate currentDate = LocalDate.now();
        if (currentDate.isEqual(expiresAt) || currentDate.isAfter(expiresAt)) {
            expiresAt = currentDate.plusYears(6);
        }
    }

}
