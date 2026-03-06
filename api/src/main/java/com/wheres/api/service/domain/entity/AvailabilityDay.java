package com.wheres.api.service.domain.entity;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Days of the week for service availability.
 * Bitmask convention (Brazilian calendar, Java Calendar compatible):
 *   SUN = bit 0 (value 1)
 *   MON = bit 1 (value 2)
 *   TUE = bit 2 (value 4)
 *   WED = bit 3 (value 8)
 *   THU = bit 4 (value 16)
 *   FRI = bit 5 (value 32)
 *   SAT = bit 6 (value 64)
 *
 * Example: Mon–Fri = 2+4+8+16+32 = 62
 */
public enum AvailabilityDay {
    SUN(0),
    MON(1),
    TUE(2),
    WED(3),
    THU(4),
    FRI(5),
    SAT(6);

    private final int bitPosition;

    AvailabilityDay(int bitPosition) {
        this.bitPosition = bitPosition;
    }

    public int getBitPosition() {
        return bitPosition;
    }

    public int getBitmaskValue() {
        return 1 << bitPosition;
    }

    public static int toBitmask(List<AvailabilityDay> days) {
        int mask = 0;
        for (AvailabilityDay day : days) {
            mask |= day.getBitmaskValue();
        }
        return mask;
    }

    public static List<AvailabilityDay> fromBitmask(int mask) {
        List<AvailabilityDay> days = new ArrayList<>();
        for (AvailabilityDay day : values()) {
            if ((mask & day.getBitmaskValue()) != 0) {
                days.add(day);
            }
        }
        return days;
    }

    /**
     * Decodes a 21-bit slots bitmask into a map of day → list of active shifts.
     * Bit layout: bit = day.bitPosition * 3 + shift.bitPosition
     * Only days with at least one active shift are included.
     */
    public static Map<AvailabilityDay, List<AvailabilityShift>> fromSlotsBitmask(int mask) {
        Map<AvailabilityDay, List<AvailabilityShift>> result = new LinkedHashMap<>();
        for (AvailabilityDay day : values()) {
            List<AvailabilityShift> shifts = new ArrayList<>();
            for (AvailabilityShift shift : AvailabilityShift.values()) {
                int bit = day.bitPosition * 3 + shift.getBitPosition();
                if ((mask & (1 << bit)) != 0) {
                    shifts.add(shift);
                }
            }
            if (!shifts.isEmpty()) {
                result.put(day, shifts);
            }
        }
        return result;
    }

    /**
     * Encodes a map of day → shifts into a 21-bit slots bitmask.
     */
    public static int toSlotsBitmask(Map<AvailabilityDay, List<AvailabilityShift>> slots) {
        int mask = 0;
        for (Map.Entry<AvailabilityDay, List<AvailabilityShift>> entry : slots.entrySet()) {
            for (AvailabilityShift shift : entry.getValue()) {
                int bit = entry.getKey().bitPosition * 3 + shift.getBitPosition();
                mask |= (1 << bit);
            }
        }
        return mask;
    }
}
