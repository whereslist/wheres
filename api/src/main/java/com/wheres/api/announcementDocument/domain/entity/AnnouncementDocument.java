package com.wheres.api.announcementDocument.domain.entity;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.GeoPointField;
import org.springframework.data.elasticsearch.core.geo.GeoPoint;

import java.util.UUID;

@Document(indexName = "announcements")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = {"id", "name"})
public class AnnouncementDocument {
    @Id
    private UUID id;
    private String slug;
    private String ownerAliasName;
    private String name;
    private String description;
    private String photoUrl;
    private String announcementType; // LOOKING_FOR | OFFERING | LOST_AND_FOUND | COMMUNITY
    private String status;           // ACTIVE | RESOLVED | EXPIRED
    private String locationLabel;
    private Double latitude;
    private Double longitude;
    private String expiresAt;
    private String createdAt;
    @GeoPointField
    private GeoPoint location;
}
