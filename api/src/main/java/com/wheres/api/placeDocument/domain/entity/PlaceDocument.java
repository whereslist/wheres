package com.wheres.api.placeDocument.domain.entity;

import org.springframework.data.annotation.Id;
import lombok.*;
import org.springframework.data.elasticsearch.annotations.Document;

import java.util.UUID;

@Document(indexName = "places")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = {"id", "name"})
public class PlaceDocument {
    @Id
    private UUID id;
    private String aliasName;
    private String name;
    private String description;
    private String photoUrl;
    private String category;
    private String address;
}