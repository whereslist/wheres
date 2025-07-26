package com.wheres.api.place.domain.model;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@ToString
public class PlaceFilter {
    private boolean isCommercial;
    @Setter(AccessLevel.NONE)
    private boolean isMobile;
    @Setter(AccessLevel.NONE)
    private boolean isNature;
    private boolean isResidence;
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
