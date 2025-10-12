package com.wheres.api.nationality.domain.entity;

import com.wheres.api.text.domain.entity.Text;
import lombok.*;

import java.io.Serial;
import java.io.Serializable;
import java.util.Locale;
import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = {"id"})
public class Nationality implements Serializable {
    @Serial
    private static final long serialVersionUID = 8808867193740301436L;
    private UUID id;
    private Text text;

    public String getName(Locale locale) {
        return this.text.translate(locale);
    }

}
