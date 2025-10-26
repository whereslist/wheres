package com.wheres.api.timeZone.domain.entity;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "timeZone")
@ToString(of = {"timeZone", "coordinates"})
public class TimeZone {
    private String timeZone;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private String coordinates;
}
