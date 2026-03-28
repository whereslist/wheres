import { Component, Input, Output, EventEmitter, signal, computed } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { MatIconModule } from '@angular/material/icon';
import { TranslateModule } from '@ngx-translate/core';

export const AVAILABILITY_DAYS = ['MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'FRIDAY', 'SATURDAY', 'SUNDAY'] as const;
export type AvailabilityDay = typeof AVAILABILITY_DAYS[number];

export interface AvailabilityRule {
  id?: string;
  dayOfWeek: string;
  startTime: string;  // "HH:mm"
  endTime: string;    // "HH:mm"
}

@Component({
  selector: 'app-weekly-availability-picker',
  standalone: true,
  imports: [CommonModule, FormsModule, MatIconModule, TranslateModule],
  templateUrl: './weekly-availability-picker.component.html',
  styleUrl: './weekly-availability-picker.component.css',
})
export class WeeklyAvailabilityPickerComponent {
  @Input() set rules(value: AvailabilityRule[]) {
    this._rules.set(value ?? []);
  }
  @Input() readonly: boolean = false;

  @Output() rulesChange = new EventEmitter<AvailabilityRule[]>();

  readonly dayOrder = AVAILABILITY_DAYS;

  _rules = signal<AvailabilityRule[]>([]);

  rulesForDay(day: AvailabilityDay): AvailabilityRule[] {
    return this._rules().filter(r => r.dayOfWeek === day);
  }

  isDayActive(day: AvailabilityDay): boolean {
    return this.rulesForDay(day).length > 0;
  }

  addBlock(day: AvailabilityDay): void {
    if (this.readonly) return;
    const existing = this.rulesForDay(day);
    let startTime = '09:00';
    let endTime = '18:00';
    if (existing.length > 0) {
      const last = existing[existing.length - 1];
      const lastEnd = last.endTime;
      if (lastEnd < '22:00') {
        startTime = lastEnd;
        const h = parseInt(lastEnd.split(':')[0], 10) + 2;
        endTime = (h < 10 ? '0' : '') + h + ':00';
        if (endTime > '23:59') endTime = '23:59';
      }
    }
    const updated = [...this._rules(), { dayOfWeek: day, startTime, endTime }];
    this._rules.set(updated);
    this.rulesChange.emit(updated);
  }

  removeBlock(day: AvailabilityDay, index: number): void {
    if (this.readonly) return;
    const dayRules = this.rulesForDay(day);
    const ruleToRemove = dayRules[index];
    const updated = this._rules().filter(r => r !== ruleToRemove);
    this._rules.set(updated);
    this.rulesChange.emit(updated);
  }

  updateTime(day: AvailabilityDay, blockIndex: number, field: 'startTime' | 'endTime', value: string): void {
    if (this.readonly) return;
    const dayRules = this.rulesForDay(day);
    const ruleToUpdate = dayRules[blockIndex];
    const updated = this._rules().map(r => {
      if (r === ruleToUpdate) {
        return { ...r, [field]: value };
      }
      return r;
    });
    this._rules.set(updated);
    this.rulesChange.emit(updated);
  }

  copyToAllDays(sourceDay: AvailabilityDay): void {
    if (this.readonly) return;
    const sourceRules = this.rulesForDay(sourceDay);
    if (sourceRules.length === 0) return;

    let updated = this._rules().filter(r => r.dayOfWeek === sourceDay);
    for (const day of this.dayOrder) {
      if (day === sourceDay) continue;
      for (const rule of sourceRules) {
        updated.push({ dayOfWeek: day, startTime: rule.startTime, endTime: rule.endTime });
      }
    }
    this._rules.set(updated);
    this.rulesChange.emit(updated);
  }
}
