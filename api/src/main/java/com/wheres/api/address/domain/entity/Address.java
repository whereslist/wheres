package com.wheres.api.address.domain.entity;

import com.wheres.api.neighborhood.domain.entity.Neighborhood;
import com.wheres.api.street.domain.entity.Street;
import lombok.*;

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
    private String number;
    private String unitNumber;
}
