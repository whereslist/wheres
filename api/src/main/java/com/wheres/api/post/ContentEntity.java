/*
package com.wheres.api.post;

import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;

*/
/**
 * Represents a content in the system.
 * A content can be a text, media, or poll.
 *
 * @author Pedro Lucas
 * @since 1.0
 *//*

@Entity
@Table(name = "contents")
@Inheritance(strategy = InheritanceType.JOINED)
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = "id")
public abstract class ContentEntity implements Serializable {

    */
/**
     * The unique identifier of the content.
     *//*

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    */
/**
     * The post to which this content belongs.
     *//*

    @ManyToOne
    @JoinColumn(name = "post_id", nullable = false)
    private PostEntity postEntity;

    public abstract void render();
}*/
