package com.whereslist.api.person.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.whereslist.api.account.entity.Account;
import com.whereslist.api.shared.model.BaseProfile;
import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import lombok.*;

import java.io.Serial;
import java.time.LocalDate;

@Entity
@Table(name = "persons", indexes = @Index(name = "idx_name", columnList = "name"))
@Getter
@Setter
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public final class Person extends BaseProfile {

    /**
     * The serial version UID.
     */
    @Serial
    private static final long serialVersionUID = -7743987892433662397L;

    /**
     * The account of the person.
     */
    @JsonIgnore
    @NotNull(message = "The account cannot be null")
    @OneToOne
    @Valid
    private Account account;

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
