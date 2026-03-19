package com.wheres.api.neighborhoodAlert.domain.model;

import java.time.Duration;

/**
 * TTL (time-to-live) rules for each alert type.
 */
public final class AlertTtl {

    private AlertTtl() {}

    public static Duration forType(NeighborhoodAlertType type) {
        return switch (type) {
            case FIRE, FLOOD, ACCIDENT, SECURITY_ALERT, SUSPICIOUS_ACTIVITY -> Duration.ofHours(6);
            case THEFT_REPORT, HAZARD, NOISE_COMPLAINT                       -> Duration.ofHours(24);
            case ROAD_BLOCKED, POWER_OUTAGE, WATER_OUTAGE                    -> Duration.ofHours(12);
            case LOST_ITEM, FOUND_ITEM, STRAY_ANIMAL                         -> Duration.ofDays(3);
            case LOST_PET, FOUND_PET                                         -> Duration.ofDays(7);
            case POTHOLE                                                      -> Duration.ofDays(7);
        };
    }

    public static AlertCategory categoryFor(NeighborhoodAlertType type) {
        return switch (type) {
            case LOST_PET, FOUND_PET, LOST_ITEM, FOUND_ITEM, STRAY_ANIMAL      -> AlertCategory.LOST_AND_FOUND;
            case SECURITY_ALERT, SUSPICIOUS_ACTIVITY, THEFT_REPORT              -> AlertCategory.SECURITY;
            case ROAD_BLOCKED, POWER_OUTAGE, WATER_OUTAGE, HAZARD,
                 NOISE_COMPLAINT, POTHOLE                                        -> AlertCategory.URBAN;
            case FIRE, FLOOD, ACCIDENT                                           -> AlertCategory.EMERGENCY;
        };
    }
}
