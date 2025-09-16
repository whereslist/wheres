package com.wheres.api.neighborhood.domain.entity;

import com.wheres.api.locality.domain.entity.Locality;
import lombok.*;

import java.io.Serial;
import java.io.Serializable;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = {"id"})
public class Neighborhood implements Serializable {
    @Serial
    private static final long serialVersionUID = -2738476077970192394L;
    private Long id;
    private String name;
    private Locality locality;
}
