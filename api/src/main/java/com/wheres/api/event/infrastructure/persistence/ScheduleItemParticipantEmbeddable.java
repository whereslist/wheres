package com.wheres.api.event.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.*;

@Embeddable
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ScheduleItemParticipantEmbeddable {

    @Column(name = "person_alias_name")
    private String personAliasName;

    @Column(name = "person_name")
    private String personName;
}
