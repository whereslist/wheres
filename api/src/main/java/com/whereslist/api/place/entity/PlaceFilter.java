package com.whereslist.api.place.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.*;

/**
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
public final class PlaceFilter {

    /**
     * Indicates whether it is commercial or not. False by default.
     */
    @Column(columnDefinition = "boolean default false", nullable = false)
    private boolean isCommercial;

    /**
     * Indicates whether it is mobile or not. False by default.
     */
    @Column(columnDefinition = "boolean default false", nullable = false)
    @Setter(AccessLevel.NONE)
    private boolean isMobile;

    /**
     * Indicates whether it is a nature or not. False by default.
     */
    @Column(columnDefinition = "boolean default false", nullable = false)
    @Setter(AccessLevel.NONE)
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

    /**
     * Sets whether the place is mobile only if is not nature.
     *
     * @param isMobile true if the place is mobile, false otherwise.
     *                 This value will only be set if the place is not nature.
     */
    public void setMobile(boolean isMobile) {
        if (!this.isNature) {
            this.isMobile = isMobile;
        }
    }

    /**
     * Sets whether the place is a nature place only if is not mobile.
     *
     * @param isNature true if the place is a nature place, false otherwise.
     *                 This value will only be set if the place is not mobile.
     */
    public void setNature(boolean isNature) {
        if (!this.isMobile) {
            this.isNature = isNature;
        }
    }

}
