package com.wheres.api.shared.feature.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotBlank;
import lombok.*;
import org.hibernate.validator.constraints.Length;

/**
 * The phone number in the international format E.164. Can be null.
 *
 * @author Pedro Lucas
 * @since 1.0
 */
@Embeddable
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = {"countryCode", "number"})
@ToString(of = {"countryCode", "number"})
public class PhoneNumberEmbeddable {

    /**
     * The country code of the number.
     */
    @Column(length = 5)
    @Length(min = 1, max = 5)
    @NotBlank(message = "The country code cannot be blank")
    private String countryCode;

    /**
     * The phone number to call, including the area code.
     */
    @Column(length = 15)
    @Length(min = 1, max = 15)
    @NotBlank(message = "The phone number cannot be blank")
    private String number;
}
