package com.wheres.api.topic.infrastructure.persistence;

import com.wheres.api.alias.infrastructure.persistence.AliasEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.io.Serial;
import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "topics", indexes = {
        @Index(name = "idx_topics_slug", columnList = "slug", unique = true),
        @Index(name = "idx_topics_channel_activity", columnList = "channel_id, last_activity_at"),
        @Index(name = "idx_topics_community", columnList = "community_id")
})
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = "id")
public class TopicEntity implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true, length = 300)
    private String slug;

    @Column(name = "channel_id", nullable = false)
    @NotNull
    private UUID channelId;

    @Column(name = "community_id", nullable = false)
    @NotNull
    private UUID communityId;

    @Column(name = "author_account_id", nullable = false)
    @NotNull
    private UUID authorAccountId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_alias_id", nullable = false)
    @NotNull
    private AliasEntity authorAlias;

    @Column(nullable = false, length = 120)
    private String title;

    @Column(nullable = false)
    private boolean pinned;

    @Column(name = "message_count", nullable = false)
    private long messageCount;

    @Column(name = "last_activity_at")
    private Instant lastActivityAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
        updatedAt = Instant.now();
        lastActivityAt = Instant.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = Instant.now();
    }
}
