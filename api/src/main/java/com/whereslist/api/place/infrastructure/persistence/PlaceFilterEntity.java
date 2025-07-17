package com.whereslist.api.place.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.*;

/**
 * The filter of the place.
 *
 * @author Pedro Lucas
 * @since 1.0
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@ToString
@Embeddable
public final class PlaceFilterEntity {

    /**
     * Indicates whether it is commercial or not. False by default.
     */
    @Column(columnDefinition = "boolean default false", nullable = false)
    private boolean isCommercial;

    /**
     * Indicates whether it is mobile or not. False by default.
     */
    @Column(columnDefinition = "boolean default false", nullable = false)
    private boolean isMobile;

    /**
     * Indicates whether it is a nature or not. False by default.
     */
    @Column(columnDefinition = "boolean default false", nullable = false)
    private boolean isNature;

    /**
     * Indicates whether it is a residence or not. False by default.
     */
    @Column(columnDefinition = "boolean default false", nullable = false)
    private boolean isResidence;

    /**
     * Indicates whether it is public a space or not. False by default.
     */
    @Column(columnDefinition = "boolean default false", nullable = false)
    private boolean isPublicSpace;
}
