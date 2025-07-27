/*
package com.wheres.api.post;

import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;

import java.util.List;

*/
/**
 * Represents a poll content in the system.
 * A poll can contain multiple options for users to choose from.
 *
 * @author Pedro Lucas
 * @since 1.0
 *//*

@Entity
@Table(name = "poll_contents")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class PollContentEntity extends ContentEntity {

    */
/**
     * The options available for the poll.
     *//*

    @ElementCollection
    private List<String> options;

    @Override
    public void render() {
        System.out.println("Enquete: " + options);
    }
}*/
