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
    private Integer rating;        // Score 0-10 from reviews
    private String priceRange;     // PriceRange enum as string
    private Long followerCount;    // Number of users following this place
    private boolean commercial;
    private boolean mobile;
    private boolean nature;
    private boolean residence;
    private boolean publicSpace;
}