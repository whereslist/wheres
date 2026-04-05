package com.wheres.api.serviceDocument.domain.entity;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.GeoPointField;
import org.springframework.data.elasticsearch.core.geo.GeoPoint;

import java.util.List;
import java.util.UUID;

@Document(indexName = "services")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = {"id", "name"})
public class ServiceDocument {
    @Id
    private UUID id;
    private String slug;
    private String ownerAliasName;
    private String name;
    private String description;
    private String photoUrl;
    private Double price;
    private String currency;
    private String priceUnit;   // TOTAL | HOURLY | DAILY | MONTHLY | PER_SESSION
    private String status;      // ACTIVE | PAUSED
    private String mode;        // REMOTE | ON_SITE | BOTH
    private String locationLabel;
    private Double rating;      // Score 1-5 from reviews
    private List<ServiceDocumentAvailabilityRule> availabilityRules;
    @GeoPointField
    private GeoPoint location;
}
