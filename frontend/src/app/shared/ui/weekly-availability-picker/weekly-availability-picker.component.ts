import { Component, Input, Output, EventEmitter } from '@angular/core';
import { CommonModule } from '@angular/common';
import { TranslateModule } from '@ngx-translate/core';

export const AVAILABILITY_DAYS = ['MON', 'TUE', 'WED', 'THU', 'FRI', 'SAT', 'SUN'] as const;
export const AVAILABILITY_SHIFTS = ['MORNING', 'AFTERNOON', 'EVENING'] as const;

export type AvailabilityDay = typeof AVAILABILITY_DAYS[number];
export type AvailabilityShift = typeof AVAILABILITY_SHIFTS[number];

// Bit position: dayIndex * 3 + shiftIndex (matches backend AvailabilityDay/AvailabilityShift bitPosition)
const DAY_BIT_POS: Record<AvailabilityDay, number> = {
  SUN: 0, MON: 1, TUE: 2, WED: 3, THU: 4, FRI: 5, SAT: 6
};
const SHIFT_BIT_POS: Record<AvailabilityShift, number> = {
  MORNING: 0, AFTERNOON: 1, EVENING: 2
};

/** Converts a Record<day, shifts[]> to the 21-bit slots bitmask. */
export function slotsToSlotsBitmask(slots: Record<string, string[]>): number {
  let mask = 0;
  for (const [day, shifts] of Object.entries(slots)) {
    const dayPos = DAY_BIT_POS[day as AvailabilityDay];
    if (dayPos == null) continue;
    for (const shift of shifts) {
      const shiftPos = SHIFT_BIT_POS[shift as AvailabilityShift];
      if (shiftPos == null) continue;
      mask |= (1 << (dayPos * 3 + shiftPos));
    }
  }
  return mask;
}

@Component({
  selector: 'app-weekly-availability-picker',
  standalone: true,
  imports: [CommonModule, TranslateModule],
  templateUrl: './weekly-availability-picker.component.html',
  styleUrl: './weekly-availability-picker.component.css',
})
export class WeeklyAvailabilityPickerComponent {
  /** slots: maps day name → list of active shift names, e.g. {MON: ['MORNING','EVENING']} */
  @Input() slots: Record<string, string[]> = {};
  @Input() readonly: boolean = false;

  @Output() slotsChange = new EventEmitter<Record<string, string[]>>();

  readonly dayOrder = AVAILABILITY_DAYS as unknown as AvailabilityDay[];
  readonly shiftOrder = AVAILABILITY_SHIFTS as unknown as AvailabilityShift[];

  isSlotActive(day: AvailabilityDay, shift: AvailabilityShift): boolean {
    return (this.slots[day] ?? []).includes(shift);
  }

  isDayActive(day: AvailabilityDay): boolean {
    return (this.slots[day]?.length ?? 0) > 0;
  }

  toggleSlot(day: AvailabilityDay, shift: AvailabilityShift): void {
    if (this.readonly) return;
    const updated = { ...this.slots };
    const dayShifts = [...(updated[day] ?? [])];
    const idx = dayShifts.indexOf(shift);
    if (idx >= 0) {
      dayShifts.splice(idx, 1);
    } else {
      dayShifts.push(shift);
    }
    if (dayShifts.length === 0) {
      delete updated[day];
    } else {
      updated[day] = dayShifts;
    }
    this.slotsChange.emit(updated);
  }
}
