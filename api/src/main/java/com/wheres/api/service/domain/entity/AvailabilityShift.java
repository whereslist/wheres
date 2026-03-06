package com.wheres.api.service.domain.entity;

import java.util.ArrayList;
import java.util.List;

/**
 * Time-of-day shifts for service availability.
 * Bitmask convention:
 *   MORNING   = bit 0 (value 1)
 *   AFTERNOON = bit 1 (value 2)
 *   EVENING   = bit 2 (value 4)
 */
public enum AvailabilityShift {
    MORNING(0),
    AFTERNOON(1),
    EVENING(2);

    private final int bitPosition;

    AvailabilityShift(int bitPosition) {
        this.bitPosition = bitPosition;
    }

    public int getBitPosition() {
        return bitPosition;
    }

    public int getBitmaskValue() {
        return 1 << bitPosition;
    }

    public static int toBitmask(List<AvailabilityShift> shifts) {
        int mask = 0;
        for (AvailabilityShift shift : shifts) {
            mask |= shift.getBitmaskValue();
        }
        return mask;
    }

    public static List<AvailabilityShift> fromBitmask(int mask) {
        List<AvailabilityShift> shifts = new ArrayList<>();
        for (AvailabilityShift shift : values()) {
            if ((mask & shift.getBitmaskValue()) != 0) {
                shifts.add(shift);
            }
        }
        return shifts;
    }
}
