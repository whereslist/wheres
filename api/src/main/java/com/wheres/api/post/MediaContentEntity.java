/*
package com.wheres.api.post;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;

*/
/**
 * Represents a media content in the system.
 * A media content can be an image, video, or any other type of media.
 * @author Pedro Lucas
 * @since 1.0
 *//*

@Entity
@Table(name = "media_contents")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class MediaContentEntity extends ContentEntity {

    */
/**
     * The URL of the media content.
     *//*

    private String mediaUrl;

    @Override
    public void render() {
        System.out.println("Mídia: " + mediaUrl);
    }
}*/
