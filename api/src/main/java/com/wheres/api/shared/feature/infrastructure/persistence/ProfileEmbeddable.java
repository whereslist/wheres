package com.wheres.api.shared.feature.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.validator.constraints.Length;

import java.io.Serializable;

@Embeddable
@Getter
@Setter
public class ProfileEmbeddable implements Serializable {

    /**
     * The name of the entity.
     */
    @Column(length = 60, nullable = false)
    @Length(min = 1, max = 60)
    @NotBlank(message = "The name cannot be blank")
    private String name;

    /**
     * (Optional) The description of the entity.
     */
    @Column(length = 120)
    @Length(max = 120)
    private String description;

    /**
     * (Optional) The photo of the entity.
     */
    @Column(name = "photo_url")
    private String photoUrl;
}