import { Component, EventEmitter, Input, Output } from '@angular/core';
import { CommonModule, CurrencyPipe } from '@angular/common';
import { MatIconModule } from '@angular/material/icon';
import { TranslateModule } from '@ngx-translate/core';
import { AvailabilityRuleSummaryDto, GeneralResponseDto, ServiceSearchResultDto } from '../../data-access/model/general-response.dto';
import { SearchCardBaseComponent } from '../search-card-base/search-card-base.component';

@Component({
  selector: 'app-service-search-card',
  imports: [
    CommonModule,
    CurrencyPipe,
    TranslateModule,
    MatIconModule,
    SearchCardBaseComponent
  ],
  templateUrl: './service-search-card.component.html',
  styleUrl: './service-search-card.component.css'
})
export class ServiceSearchCardComponent {
  @Input() result!: ServiceSearchResultDto | GeneralResponseDto;
  @Input() compact = false;
  @Input() showPreview = true;
  @Input() showEntityBadge = false;

  @Output() cardClick = new EventEmitter<GeneralResponseDto>();
  @Output() previewClick = new EventEmitter<GeneralResponseDto>();

  serviceColor = '#4a90e2';

  get price(): number | undefined {
    return (this.result as GeneralResponseDto)?.price;
  }

  get currency(): string {
    return (this.result as GeneralResponseDto)?.currency || 'USD';
  }

  get priceUnit(): string | undefined {
    return (this.result as GeneralResponseDto)?.priceUnit;
  }

  get isPaused(): boolean {
    return (this.result as GeneralResponseDto)?.serviceStatus === 'PAUSED';
  }

  get serviceMode(): string | undefined {
    return (this.result as GeneralResponseDto)?.serviceMode;
  }

  get priceUnitKey(): string {
    return 'service.priceUnit.' + (this.priceUnit?.toLowerCase().replace('_', '') ?? 'total');
  }

  get rating(): number | undefined {
    return (this.result as GeneralResponseDto)?.rating;
  }

  get availabilityBadge(): string | null {
    const rules = (this.result as GeneralResponseDto)?.availabilityRules;
    if (!rules?.length) return null;

    const dayPart = this.formatDays(rules);
    const timePart = this.formatTimeRange(rules);
    return [dayPart, timePart].filter(Boolean).join(' · ') || null;
  }

  private formatDays(rules: AvailabilityRuleSummaryDto[]): string {
    const dayOrder = ['MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'FRIDAY', 'SATURDAY', 'SUNDAY'];
    const uniqueDays = [...new Set(rules.map(rule => rule.dayOfWeek))];
    const sortedDays = uniqueDays.sort((left, right) => dayOrder.indexOf(left) - dayOrder.indexOf(right));

    const weekdays = ['MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'FRIDAY'];
    const weekend = ['SATURDAY', 'SUNDAY'];
    const hasAllWeekdays = weekdays.every(day => uniqueDays.includes(day));
    const hasWeekend = weekend.some(day => uniqueDays.includes(day));

    if (hasAllWeekdays && !hasWeekend) {
      return 'Seg–Sex';
    }

    if (hasAllWeekdays && hasWeekend) {
      return 'Seg–Dom';
    }

    const labels: Record<string, string> = {
      MONDAY: 'Seg', TUESDAY: 'Ter', WEDNESDAY: 'Qua', THURSDAY: 'Qui',
      FRIDAY: 'Sex', SATURDAY: 'Sáb', SUNDAY: 'Dom'
    };

    return sortedDays.map(day => labels[day] ?? day).join(', ');
  }

  private formatTimeRange(rules: AvailabilityRuleSummaryDto[]): string {
    const starts = rules.map(rule => rule.startTime).sort();
    const ends = rules.map(rule => rule.endTime).sort();
    if (!starts.length || !ends.length) {
      return '';
    }
    return starts[0] + '–' + ends[ends.length - 1];
  }

  onCardClick(result: GeneralResponseDto): void {
    this.cardClick.emit(result);
  }

  onPreviewClick(result: GeneralResponseDto): void {
    this.previewClick.emit(result);
  }
}
