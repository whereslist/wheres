package com.wheres.api.favorite.infrastructure.persistence;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "favorites",
        uniqueConstraints = @UniqueConstraint(columnNames = {"follower_id", "target_type", "target_id"}),
        indexes = {
                @Index(name = "idx_favorites_target", columnList = "target_type, target_id"),
                @Index(name = "idx_favorites_follower", columnList = "follower_id, created_at"),
                @Index(name = "idx_favorites_target_created", columnList = "target_type, target_id, created_at")
        })
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = "id")
public class FavoriteEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @Column(name = "follower_id", nullable = false)
    private UUID followerId;
    @Column(name = "target_type", nullable = false)
    private String targetType;
    @Column(name = "target_id", nullable = false)
    private UUID targetId;
    @Column(name = "created_at")
    private Instant createdAt;
}
