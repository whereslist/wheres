package com.wheres.api.postalCode.domain.entity;

import com.wheres.api.country.domain.entity.Country;
import lombok.*;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = {"id", "code"})
public class PostalCode {
    Long id;
    String code;
    Country country;
}
