package com.wheres.api.productDocument.domain.entity;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;

import java.util.UUID;

@Document(indexName = "products")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = {"id", "name"})
public class ProductDocument {
    @Id
    private UUID id;
    private String slug;
    private String ownerAliasName;
    private String name;
    private String description;
    private String photoUrl;
    private Double price;
    private String currency;
    private String condition;    // NEW | USED
    private String status;       // ACTIVE | SOLD | PAUSED
    private String locationLabel;
    private Double latitude;
    private Double longitude;
}
