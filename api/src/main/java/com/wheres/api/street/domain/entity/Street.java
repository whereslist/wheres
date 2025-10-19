package com.wheres.api.street.domain.entity;

import com.wheres.api.city.domain.entity.City;
import com.wheres.api.locality.domain.entity.Locality;
import com.wheres.api.neighborhood.domain.entity.Neighborhood;
import com.wheres.api.postalCode.domain.entity.PostalCode;
import lombok.*;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = {"id", "name"})
public class Street {
    private Long id;
    private String name;
    private City city;
    private Locality locality;
    private Neighborhood neighborhood;
    private PostalCode postalCode;
}
