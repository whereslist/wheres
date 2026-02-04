package com.wheres.api.personDocument.domain.entity;

import jakarta.persistence.Id;
import lombok.*;
import org.springframework.data.elasticsearch.annotations.Document;

import java.util.UUID;

@Document(indexName = "persons" )
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@EqualsAndHashCode(of = "id")
@ToString(of = {"id", "name"})
public class PersonDocument {
    @Id
    private UUID id;
    private String type = "persons";
    private String aliasName;
    private String photoUrl;
    private String name;
    private String description;
    private Long followerCount;
    private Long followingCount;
}
