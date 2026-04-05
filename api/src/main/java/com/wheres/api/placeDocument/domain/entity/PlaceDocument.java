package com.wheres.api.placeDocument.domain.entity;

import org.springframework.data.annotation.Id;
import lombok.*;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.GeoPointField;
import org.springframework.data.elasticsearch.core.geo.GeoPoint;

import java.util.ArrayList;
import java.util.List;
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
    private Double rating;        // Score 1-5 from reviews
    private String priceRange;     // PriceRange enum as string
    private Long followerCount;    // Number of users following this place
    private boolean commercial;
    private boolean mobile;
    private boolean nature;
    private boolean residence;
    private boolean publicSpace;
    private List<String> tags = new ArrayList<>();
    private String dataSource;     // null = user-created, "OVERTURE", "GOOGLE_PLACES", etc.
    @GeoPointField
    private GeoPoint location;
}
