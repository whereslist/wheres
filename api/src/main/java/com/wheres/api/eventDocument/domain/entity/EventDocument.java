package com.wheres.api.eventDocument.domain.entity;

import org.springframework.data.annotation.Id;
import lombok.*;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.GeoPointField;
import org.springframework.data.elasticsearch.core.geo.GeoPoint;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Document(indexName = "events")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = {"id", "name"})
public class EventDocument {
    @Id
    private UUID id;
    private String aliasName;
    private String name;
    private String description;
    private String photoUrl;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private String eventType;
    private String status;
    private String placeName;
    private String address;
    private Long followerCount;    // Number of users interested in this event
    private List<String> tags = new ArrayList<>();
    private Double latitude;
    private Double longitude;
    @GeoPointField
    private GeoPoint location;
}
