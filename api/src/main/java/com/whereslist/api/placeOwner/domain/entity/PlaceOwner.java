package com.whereslist.api.placeOwner.domain.entity;

import com.whereslist.api.account.entity.Account;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = "id")
public class PlaceOwner {
    private Long id;
    private Account account;
}
