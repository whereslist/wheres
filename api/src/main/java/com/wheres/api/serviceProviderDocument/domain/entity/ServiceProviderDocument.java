package com.wheres.api.serviceProviderDocument.domain.entity;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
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
    private List<String> tags = new ArrayList<>();
    private String photoUrl;
    private Double rating;
    private Integer reviewsCount;
    private String address;
    private Double latitude;
    private Double longitude;
    private List<String> languages = new ArrayList<>();
    private String availabilityNote;
    private String responseTimeNote;
    private String contactPhone;
    private String contactEmail;
    private String about;
    private List<String> galleryUrls = new ArrayList<>();
    private Map<String, String> socialLinks;
    private Integer experienceYears;
}
