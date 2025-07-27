/*
package com.wheres.api.post;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;

*/
/**
 * Represents a text content in the system.
 * A text content can be a simple text post or a description of a media.
 *
 * @author Pedro Lucas
 * @since 1.0
 *//*

@Entity
@Table(name = "text_contents")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class TextContentEntity extends ContentEntity {

    */
/**
     * The text content of the post.
     *//*

    private String textContent;

    @Override
    public void render() {
        System.out.println("Texto: " + textContent);
    }
}*/
