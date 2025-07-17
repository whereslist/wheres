package com.whereslist.api.search.domain.entity;

import lombok.*;
import org.springframework.data.elasticsearch.annotations.Document;

@Document(indexName = "persons" )
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@EqualsAndHashCode(of = "id")
@ToString(of = {"id", "name"})
public class PersonDocument {
    private Long id;
    private String alias;
    private String name;
    private String description;
}
