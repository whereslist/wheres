package com.wheres.api.neighborhood.domain.entity;

import com.wheres.api.locality.domain.entity.Locality;
import com.wheres.api.text.domain.entity.Text;
import lombok.*;

import java.io.Serial;
import java.io.Serializable;
import java.util.Locale;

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
    private Text text;
    private Locality locality;

    public String getName(Locale locale) {
        return this.text.translate(locale);
    }

}
