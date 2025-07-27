package com.wheres.api.alias.domain.entity;

import com.wheres.api.alias.domain.model.AliasType;
import lombok.*;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = {"id", "aliasName"})
@ToString(of = {"id", "aliasName"})
public class Alias {
    private Long id;
    private String aliasName;
    private AliasType aliasType;
}
