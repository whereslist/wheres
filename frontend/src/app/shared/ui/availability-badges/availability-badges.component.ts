import { Component, Input } from '@angular/core';
import { CommonModule } from '@angular/common';
import { TranslateModule, TranslateService } from '@ngx-translate/core';
import { MatTooltipModule } from '@angular/material/tooltip';

const ALL_DAYS = ['MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'FRIDAY', 'SATURDAY', 'SUNDAY'] as const;

export interface AvailabilityRuleBadge {
  dayOfWeek: string;
  startTime: string;
  endTime: string;
}

@Component({
  selector: 'app-availability-badges',
  standalone: true,
  imports: [CommonModule, TranslateModule, MatTooltipModule],
  templateUrl: './availability-badges.component.html',
  styleUrl: './availability-badges.component.css',
})
export class AvailabilityBadgesComponent {
  @Input() rules: AvailabilityRuleBadge[] = [];

  readonly allDays = ALL_DAYS;

  constructor(private translate: TranslateService) {}

  getRulesForDay(day: string): AvailabilityRuleBadge[] {
    return this.rules.filter(r => r.dayOfWeek === day);
  }

  getDayColorClass(day: string): string {
    const count = this.getRulesForDay(day).length;
    if (count === 0) return 'inactive';
    if (count === 1) return 'level-low';
    if (count === 2) return 'level-partial';
    return 'level-full';
  }

  getTooltip(day: string): string {
    const dayRules = this.getRulesForDay(day);
    if (!dayRules.length) return '';
    return dayRules
      .map(r => `${r.startTime} – ${r.endTime}`)
      .join('\n');
  }

  getTotalHours(day: string): string {
    const dayRules = this.getRulesForDay(day);
    if (!dayRules.length) return '';
    let total = 0;
    for (const r of dayRules) {
      const [sh, sm] = r.startTime.split(':').map(Number);
      const [eh, em] = r.endTime.split(':').map(Number);
      total += (eh * 60 + em - sh * 60 - sm) / 60;
    }
    return total % 1 === 0 ? `${total}h` : `${total.toFixed(1)}h`;
  }
}
