package com.wheres.api.shared.feature.domain.entity;

import lombok.*;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = {"countryCode", "number"})
@ToString(of = {"countryCode", "number"})
public class PhoneNumber {
    private static final String PLUS_SIGN = "+";
    private String countryCode;
    private String number;

    /**
     * Get the full country code with the plus sign.
     *
     * @return The full countryCode.
     */
    public String getCountryCodeWithPlusSign() {
        return PLUS_SIGN + countryCode;
    }
}
