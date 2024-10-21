package com.whereslist.api.accountSecurityDetail.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.whereslist.api.account.entity.Account;
import com.whereslist.api.country.entity.Country;
import com.whereslist.api.nationality.entity.Nationality;
import com.whereslist.api.shared.enumerator.Gender;
import com.whereslist.api.shared.validation.annotation.ValidDateOfBirth;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Past;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;

/**
 * @author Pedro Lucas
 * @since 1.0
 */
@Entity
@Table(name = "account_security_details")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = "id")
public final class AccountSecurityDetail implements Serializable {

    /**
     * The serialVersionUID.
     */
    @Serial
    private static final long serialVersionUID = 3585858950258340583L;

    /**
     * The unique identifier for the account security detail.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The account.
     */
    @JsonIgnore
    @OneToOne
    @Valid
    private Account account;

    /**
     * The country of residence of the account holder.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "country_of_residence_id")
    private Country countryOfResidence;

    /**
     * The ID number in the country of residence of the account holder.
     */
    @Column(name = "id_number", nullable = false)
    @JsonIgnore
    @NotBlank(message = "The ID number cannot be blank")
    private String countryIDNumber;

    /**
     * The date of birth of the account holder. Must be in the past.
     */
    @Column(columnDefinition = "DATE", length = 10, nullable = false)
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    @Past(message = "The date of birth must be in the past.")
    @ValidDateOfBirth
    private LocalDate dateOfBirth;

    /**
     * The gender of the account holder
     */
    @Column(name = "gender", nullable = false)
    @Enumerated(EnumType.ORDINAL)
    private Gender gender;

    /**
     * The nationality of the account holder.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nationality_id", referencedColumnName = "id", nullable = false)
    private Nationality nationality;

    /**
     * The pin code to confirm the account.
     * Note: The pin code will be stored encrypted in the database.
     */
    @Column(name = "pin_code", nullable = false)
    @JsonIgnore
    @NotBlank(message = "The pin code cannot be blank")
    private String pinCode;
}