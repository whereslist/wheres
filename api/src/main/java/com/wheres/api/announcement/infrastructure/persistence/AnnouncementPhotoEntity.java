package com.wheres.api.announcement.infrastructure.persistence;

import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "announcement_photos", indexes = {
        @Index(name = "idx_announcement_photos_announcement", columnList = "announcement_id")
})
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
public class AnnouncementPhotoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "announcement_id", nullable = false)
    private AnnouncementEntity announcement;

    @Column(length = 2000, nullable = false)
    private String url;

    @Column(name = "display_order", nullable = false)
    private int displayOrder;
}
