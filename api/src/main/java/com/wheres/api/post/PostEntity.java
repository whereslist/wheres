/*
package com.wheres.api.post;

import com.wheres.api.alias.infrastructure.persistence.AliasEntity;
import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

*/
/**
 * Represents a post in the system.
 * A post can contain multiple contents, such as text, images, or polls.
 *
 * @author Pedro Lucas
 * @since 1.0
 *//*

@Entity
@Table(name = "posts")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = {"id"})
public class PostEntity implements Serializable {

    */
/**
     * The unique identifier of the post.
     *//*

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    */
/**
     * The alias of the author of the post.
     *//*

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "alias_id", nullable = false)
    private AliasEntity author;

    */
/**
     * The content of the post.
     *//*

    @OneToMany(cascade = CascadeType.ALL, mappedBy = "post", fetch = FetchType.LAZY)
    private List<ContentEntity> contentEntities = new ArrayList<>();

    */
/**
     * The date of creation of the post.
     *//*

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    */
/**
     * The date of last update of the post.
     *//*

    @Column(nullable = false)
    private LocalDateTime updatedAt = LocalDateTime.now();

    */
/**
     * (Optional) Represents the parent post of this post.
     * If the post is an original post, this field will be null.
     * If the post is a reply or reposted, this field will point to the original post.
     *//*

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_post_id")
    private PostEntity parentPostEntity;

    */
/**
     * The aliases mentioned in the post.
     *//*

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "post_mentions",
            joinColumns = @JoinColumn(name = "post_id"),
            inverseJoinColumns = @JoinColumn(name = "alias_id")
    )
    private Set<AliasEntity> mentions = new HashSet<>();
}
*/
