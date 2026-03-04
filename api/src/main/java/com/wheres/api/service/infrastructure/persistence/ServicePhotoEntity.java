package com.wheres.api.service.infrastructure.persistence;

import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "service_photos", indexes = {
        @Index(name = "idx_service_photos_service", columnList = "service_id")
})
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
public class ServicePhotoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "service_id", nullable = false)
    private ServiceEntity service;

    @Column(length = 2000, nullable = false)
    private String url;

    @Column(name = "display_order", nullable = false)
    private int displayOrder;
}
