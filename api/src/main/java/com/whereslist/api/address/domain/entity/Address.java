package com.whereslist.api.address.domain.entity;

import com.whereslist.api.addressLine.domain.entity.AddressLine;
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
    private AddressLine addressLine;
    private String number;
    private String unitNumber;
}
