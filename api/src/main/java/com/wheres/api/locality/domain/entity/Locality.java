package com.wheres.api.locality.domain.entity;

import com.wheres.api.city.domain.entity.City;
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
public class Locality implements Serializable {
    @Serial
    private static final long serialVersionUID = 1312963414644435632L;
    private Long id;
    private String name;
    private City city;
}
