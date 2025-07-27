package com.wheres.api.placeOwner.domain.entity;

import com.wheres.api.account.domain.entity.Account;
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
    private Account account;
}
