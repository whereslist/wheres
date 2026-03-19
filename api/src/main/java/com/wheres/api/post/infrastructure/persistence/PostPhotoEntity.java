package com.wheres.api.post.infrastructure.persistence;

import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "post_photos", indexes = {
        @Index(name = "idx_post_photos_post", columnList = "post_id")
})
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString(of = "id")
public class PostPhotoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "post_id", nullable = false)
    private PostEntity post;

    @Column(nullable = false, length = 500)
    private String url;

    @Column(name = "display_order", nullable = false)
    private int displayOrder;
}
