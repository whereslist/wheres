package com.wheres.api.follow.infrastructure.persistence;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

/**
 * The Follow entity represents a follow relationship between a follower and a target (which can be of various types).
 *
 * @author Pedro Lucas
 * @since 1.0
 */
@Entity
@Table(name = "follows",
        uniqueConstraints = @UniqueConstraint(columnNames = {"follower_id", "target_type", "target_id"}),
        indexes = {
                @Index(name = "idx_follows_target", columnList = "target_type, target_id"),
                @Index(name = "idx_follows_follower", columnList = "follower_id, created_at"),
                @Index(name = "idx_follows_target_created", columnList = "target_type, target_id, created_at")
        })
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = "id")
public class FollowEntity {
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
