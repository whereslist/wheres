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
    const rules = this.service?.availabilityRules;
    if (!rules?.length) return null;

    const DAY_ORDER = ['MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'FRIDAY', 'SATURDAY', 'SUNDAY'];
    const uniqueDays = [...new Set(rules.map(r => r.dayOfWeek))];
    const sortedDays = uniqueDays.sort((a, b) => DAY_ORDER.indexOf(a) - DAY_ORDER.indexOf(b));

    let dayPart = '';
    const weekdays = ['MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'FRIDAY'];
    const weekend = ['SATURDAY', 'SUNDAY'];
    const hasAllWeekdays = weekdays.every(d => uniqueDays.includes(d));
    const hasWeekend = weekend.some(d => uniqueDays.includes(d));
    if (hasAllWeekdays && !hasWeekend) {
      dayPart = 'Seg–Sex';
    } else if (hasAllWeekdays && hasWeekend) {
      dayPart = 'Seg–Dom';
    } else {
      const labels: Record<string, string> = {
        MONDAY: 'Seg', TUESDAY: 'Ter', WEDNESDAY: 'Qua', THURSDAY: 'Qui',
        FRIDAY: 'Sex', SATURDAY: 'Sáb', SUNDAY: 'Dom'
      };
      dayPart = sortedDays.map(d => labels[d] ?? d).join(', ');
    }

    const starts = rules.map(r => r.startTime).sort();
    const ends = rules.map(r => r.endTime).sort();
    const timePart = starts[0] + '–' + ends[ends.length - 1];

    return [dayPart, timePart].filter(Boolean).join(' · ') || null;
  }
}
