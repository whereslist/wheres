package com.whereslist.api.shared.domain.entity;

import com.whereslist.api.alias.domain.entity.Alias;
import com.whereslist.api.post.entity.PostEntity;
import lombok.*;

import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = {"id", "alias", "description", "photoUrl"})
public abstract class BaseProfile {
    private Long id;
    private String name;
    private String description;
    private String photoUrl;
    private Alias alias;
    private Set<PostEntity> posts =  new HashSet<>();
}
