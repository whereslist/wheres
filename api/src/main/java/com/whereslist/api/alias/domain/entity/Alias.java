package com.whereslist.api.alias.domain.entity;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = {"id", "aliasName"})
@ToString(of = {"id", "aliasName"})
public class Alias {
    private Long id;
    private String aliasName;
    private String aliasType;
}
