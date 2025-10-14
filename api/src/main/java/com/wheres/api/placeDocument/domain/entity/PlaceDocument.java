package com.wheres.api.placeDocument.domain.entity;

import lombok.*;
import org.springframework.data.elasticsearch.annotations.Document;

@Document(indexName = "places")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = {"id", "name"})
public class PlaceDocument {
    private Long id;
    private String aliasName;
    private String name;
    private String description;
}