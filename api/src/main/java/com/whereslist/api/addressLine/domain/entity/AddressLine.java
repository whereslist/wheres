package com.whereslist.api.addressLine.domain.entity;

import com.whereslist.api.district.domain.entity.District;
import com.whereslist.api.postalCode.domain.entity.PostalCode;
import lombok.*;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = {"id", "name"})
public class AddressLine {
    Long id;
    String name;
    District district;
    PostalCode postalCode;
}
