import { Component, Input, OnChanges } from '@angular/core';
import { CommonModule } from '@angular/common';
import { TranslateModule, TranslateService } from '@ngx-translate/core';
import { MatTooltipModule } from '@angular/material/tooltip';

const ALL_DAYS = ['MON', 'TUE', 'WED', 'THU', 'FRI', 'SAT', 'SUN'] as const;

@Component({
  selector: 'app-availability-badges',
  standalone: true,
  imports: [CommonModule, TranslateModule, MatTooltipModule],
  templateUrl: './availability-badges.component.html',
  styleUrl: './availability-badges.component.css',
})
export class AvailabilityBadgesComponent implements OnChanges {
  /** Map of day name → list of active shift names, e.g. {MON: ['MORNING','EVENING']} */
  @Input() slots: Record<string, string[]> = {};

  readonly allDays = ALL_DAYS;

  constructor(private translate: TranslateService) {}

  ngOnChanges(): void {}

  getShiftsForDay(day: string): string[] {
    return this.slots[day] ?? [];
  }

  getDayColorClass(day: string): string {
    const count = this.getShiftsForDay(day).length;
    if (count === 0) return 'inactive';
    if (count === 1) return 'level-low';
    if (count === 2) return 'level-partial';
    return 'level-full';
  }

  getTooltip(day: string): string {
    const shifts = this.getShiftsForDay(day);
    if (!shifts.length) return '';
    return shifts
      .map(s => this.translate.instant('availability.shifts.' + s))
      .join(' · ');
  }
}
