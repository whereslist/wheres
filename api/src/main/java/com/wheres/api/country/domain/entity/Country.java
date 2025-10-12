package com.wheres.api.country.domain.entity;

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
public class Country implements Serializable {
    @Serial
    private static final long serialVersionUID = 701250980332247154L;
    private UUID id;
    private Text text;
    private String countryCodeAlpha2;
    private String countryCodeAlpha3;

    public String getName(Locale locale) {
        return this.text.translate(locale);
    }
}
