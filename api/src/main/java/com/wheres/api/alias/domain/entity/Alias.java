package com.wheres.api.alias.domain.entity;

import com.wheres.api.alias.domain.model.AliasType;
import lombok.*;

import java.io.Serial;
import java.io.Serializable;
import java.util.UUID;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = {"id", "aliasName"})
@ToString(of = {"id", "aliasName"})
public class Alias implements Serializable {
    /**
     * The serialVersionUID.
     */
    @Serial
    private static final long serialVersionUID = -5274739887916532731L;

    private UUID id;
    private String aliasName;
    private AliasType aliasType;
}
