package com.wheres.api.postDocument.domain.entity;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.GeoPointField;
import org.springframework.data.elasticsearch.core.geo.GeoPoint;

import java.util.List;
import java.util.UUID;

@Document(indexName = "posts")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = {"id", "ownerAliasName"})
public class PostDocument {
    @Id
    private UUID id;
    private String slug;
    private String ownerAliasName;
    private String contentPreview;
    private String photoUrl;
    private String audienceType;
    private List<String> mentionedAliasNames;
    private String locationLabel;
    private String createdAt;
    private long commentCount;
    private long reactionCount;
    @GeoPointField
    private GeoPoint location;
}
