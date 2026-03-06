import { Component, Input } from '@angular/core';
import { CommonModule, CurrencyPipe } from '@angular/common';
import { RouterModule } from '@angular/router';
import { MatIconModule } from '@angular/material/icon';
import { TranslateModule } from '@ngx-translate/core';
import { ServiceCardData } from '../../data-access/model/service.model';
import { AvatarComponent } from '../../../core/ui/avatar/avatar.component';

@Component({
  selector: 'app-service-card',
  imports: [CommonModule, RouterModule, MatIconModule, TranslateModule, CurrencyPipe, AvatarComponent],
  templateUrl: './service-card.component.html',
  styleUrl: './service-card.component.css'
})
export class ServiceCardComponent {
  @Input() service!: ServiceCardData;

  get photoUrl(): string | null {
    if ('photoUrl' in this.service && this.service.photoUrl) return this.service.photoUrl;
    if ('photoUrls' in this.service) return this.service.photoUrls?.[0] ?? null;
    return null;
  }

  get reviewScore(): number | null {
    if ('reviewScore' in this.service) return this.service.reviewScore ?? null;
    if ('reviewSummary' in this.service) return this.service.reviewSummary?.score ?? null;
    return null;
  }

  get reviewCount(): number | null {
    if ('reviewCount' in this.service) return this.service.reviewCount ?? null;
    if ('reviewSummary' in this.service) return this.service.reviewSummary?.reviewsQuantity ?? null;
    return null;
  }

  get isPaused(): boolean {
    return this.service?.status === 'PAUSED';
  }

  get priceUnitKey(): string {
    return 'service.priceUnit.' + (this.service?.priceUnit?.toLowerCase().replace('_', '') ?? 'total');
  }

  get availabilityBadge(): string | null {
    const slots: Record<string, string[]> = ('availableSlots' in this.service)
      ? (this.service.availableSlots ?? {}) : {};
    const days = Object.keys(slots);
    if (!days.length) return null;

    const DAY_ORDER = ['MON', 'TUE', 'WED', 'THU', 'FRI', 'SAT', 'SUN'];
    const sortedDays = days.slice().sort((a, b) => DAY_ORDER.indexOf(a) - DAY_ORDER.indexOf(b));

    let dayPart = '';
    const weekdays = ['MON', 'TUE', 'WED', 'THU', 'FRI'];
    const weekend = ['SAT', 'SUN'];
    const hasAllWeekdays = weekdays.every(d => days.includes(d));
    const hasWeekend = weekend.some(d => days.includes(d));
    if (hasAllWeekdays && !hasWeekend) {
      dayPart = 'Seg–Sex';
    } else if (hasAllWeekdays && hasWeekend) {
      dayPart = 'Seg–Dom';
    } else {
      const labels: Record<string, string> = {
        SUN: 'Dom', MON: 'Seg', TUE: 'Ter', WED: 'Qua',
        THU: 'Qui', FRI: 'Sex', SAT: 'Sáb'
      };
      dayPart = sortedDays.map(d => labels[d] ?? d).join(', ');
    }

    const allShifts = new Set(days.flatMap(d => slots[d] ?? []));
    const shiftLabels: Record<string, string> = {
      MORNING: 'Manhã', AFTERNOON: 'Tarde', EVENING: 'Noite'
    };
    const shiftOrder = ['MORNING', 'AFTERNOON', 'EVENING'];
    const shiftPart = shiftOrder.filter(s => allShifts.has(s)).map(s => shiftLabels[s]).join('/');

    return [dayPart, shiftPart].filter(Boolean).join(' · ') || null;
  }
}
