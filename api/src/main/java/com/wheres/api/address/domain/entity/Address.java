package com.wheres.api.address.domain.entity;

import com.wheres.api.country.domain.entity.Country;
import com.wheres.api.region.domain.entity.Region;
import com.wheres.api.street.domain.entity.Street;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = "id")
public class Address {
    private Long id;
    private Street street;
    private Country country;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private String formattedAddress;
    private Region region;
    private String number;
    private String unitNumber;
}
