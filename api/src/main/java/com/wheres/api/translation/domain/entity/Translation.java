package com.wheres.api.translation.domain.entity;

import com.wheres.api.language.domain.entity.Language;
import lombok.*;

import java.io.Serial;
import java.io.Serializable;
import java.util.UUID;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = {"id", "name"})
public class Translation implements Serializable {
    @Serial
    private static final long serialVersionUID = -7104782830191603009L;
    private UUID id;
    private String name;
    private Language language;

    public String getLanguageCode() {
        return language != null ? language.getLanguageCode() : null;
    }
}