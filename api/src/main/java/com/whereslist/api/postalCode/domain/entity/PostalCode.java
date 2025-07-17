package com.whereslist.api.postalCode.domain.entity;

import com.whereslist.api.country.domain.entity.Country;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = {"id", "code"})
public class PostalCode {
    Long id;
    String code;
    Country country;
}
