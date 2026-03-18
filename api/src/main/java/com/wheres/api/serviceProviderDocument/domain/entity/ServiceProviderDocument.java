package com.wheres.api.serviceProviderDocument.domain.entity;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.GeoPointField;
import org.springframework.data.elasticsearch.core.geo.GeoPoint;

import java.util.List;
import java.util.UUID;

@Document(indexName = "service_providers")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = {"id", "name"})
public class ServiceProviderDocument {
    @Id
    private UUID id;
    private String aliasName;
    private String name;
    private String description;
    private String photoUrl;
    private Double startingPrice;
    private String currency;
    private Double rating;
    private Integer reviewsCount;
    private String categoryName;
    private List<String> tags;
    private String availabilityNote;
    private String locationLabel;
    @GeoPointField
    private GeoPoint location;
}
