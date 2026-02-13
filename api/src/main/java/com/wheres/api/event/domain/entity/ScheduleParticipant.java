package com.wheres.api.event.domain.entity;

import lombok.*;

import java.io.Serial;
import java.io.Serializable;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ScheduleParticipant implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String personAliasName;
    private String personName;
}
