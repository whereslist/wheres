package com.wheres.api.activityDocument.domain.entity;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.GeoPointField;
import org.springframework.data.elasticsearch.core.geo.GeoPoint;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Document(indexName = "activities")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = {"id", "slug", "name"})
public class ActivityDocument {

    @Id
    private UUID id;
    private String slug;
    private String name;
    private String description;
    private String photoUrl;
    private Instant nextOccurrence;
    private String placeName;
    private String address;
    private String status;
    private Long participantCount;
    private List<String> tags = new ArrayList<>();

    @GeoPointField
    private GeoPoint location;
}
