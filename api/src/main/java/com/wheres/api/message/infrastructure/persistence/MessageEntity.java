package com.wheres.api.message.infrastructure.persistence;

import com.wheres.api.alias.infrastructure.persistence.AliasEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.io.Serial;
import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "messages", indexes = {
        @Index(name = "idx_messages_topic_created", columnList = "topic_id, created_at"),
        @Index(name = "idx_messages_author_account", columnList = "author_account_id")
})
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = "id")
public class MessageEntity implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "topic_id", nullable = false)
    @NotNull
    private UUID topicId;

    @Column(name = "author_account_id", nullable = false)
    @NotNull
    private UUID authorAccountId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_alias_id", nullable = false)
    @NotNull
    private AliasEntity authorAlias;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
    }
}
