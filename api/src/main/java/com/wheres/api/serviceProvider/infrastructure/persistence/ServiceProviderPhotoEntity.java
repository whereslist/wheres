package com.wheres.api.serviceProvider.infrastructure.persistence;

import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "service_provider_photos", indexes = {
        @Index(name = "idx_service_provider_photos_provider", columnList = "service_provider_id")
})
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
public class ServiceProviderPhotoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "service_provider_id", nullable = false)
    private ServiceProviderEntity serviceProvider;

    @Column(length = 2000, nullable = false)
    private String url;

    @Column(name = "display_order", nullable = false)
    private int displayOrder;
}