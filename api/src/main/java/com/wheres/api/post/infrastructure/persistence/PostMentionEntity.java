package com.wheres.api.post.infrastructure.persistence;

import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "post_mentions", indexes = {
        @Index(name = "idx_post_mentions_post", columnList = "post_id"),
        @Index(name = "idx_post_mentions_alias", columnList = "alias_name")
})
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString(of = {"id", "aliasName"})
public class PostMentionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "post_id", nullable = false)
    private PostEntity post;

    @Column(name = "alias_name", nullable = false, length = 100)
    private String aliasName;
}
