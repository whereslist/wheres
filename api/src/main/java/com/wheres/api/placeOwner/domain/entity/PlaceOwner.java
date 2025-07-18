package com.wheres.api.placeOwner.domain.entity;

import lombok.*;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = "id")
public class PlaceOwner {
    private Long id;
    private Long accountId;
}
