import { Component, EventEmitter, inject, Input, Output } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatIconModule } from '@angular/material/icon';
import { EventSearchResultDto, GeneralResponseDto } from '../../data-access/model/general-response.dto';
import { SearchCardBaseComponent } from '../search-card-base/search-card-base.component';
import { TranslateService } from "@ngx-translate/core";

/**
 * Event-specific search card with date and venue information.
 * Uses purple/violet theme for events - festive and distinctive.
 */
@Component({
  selector: 'app-event-search-card',
  imports: [
    CommonModule,
    MatIconModule,
    SearchCardBaseComponent
  ],
  templateUrl: './event-search-card.component.html',
  styleUrl: './event-search-card.component.css'
})
export class EventSearchCardComponent {
  @Input() result!: EventSearchResultDto | GeneralResponseDto;
  @Input() compact = false;
  @Input() showPreview = true;

  @Output() cardClick = new EventEmitter<GeneralResponseDto>();
  @Output() previewClick = new EventEmitter<GeneralResponseDto>();

  private translate = inject(TranslateService);

  // Purple theme for events - festive and distinctive
  eventColor = '#7C4DFF';

  /**
   * Gets the startDate from result, supporting both EventSearchResultDto and GeneralResponseDto.
   * GeneralResponseDto now includes optional startDate field from backend.
   */
  get startDate(): string | undefined {
    return (this.result as GeneralResponseDto)?.startDate;
  }

  /**
   * Gets the endDate from EventSearchResultDto.
   */
  get endDate(): string | undefined {
    return (this.result as EventSearchResultDto)?.endDate;
  }

  /**
   * Gets the placeName from result, supporting both EventSearchResultDto and GeneralResponseDto.
   */
  get placeName(): string | undefined {
    return (this.result as GeneralResponseDto)?.placeName;
  }

  /**
   * Gets the address from EventSearchResultDto.
   */
  get address(): string | undefined {
    return (this.result as EventSearchResultDto)?.address;
  }

  /**
   * Gets the isHappening status from result.
   */
  get isHappening(): boolean | undefined {
    return (this.result as GeneralResponseDto)?.isHappening;
  }

  /**
   * Gets the isPast status from EventSearchResultDto.
   */
  get isPast(): boolean | undefined {
    return (this.result as EventSearchResultDto)?.isPast;
  }

  private isEventResult(result: GeneralResponseDto): result is EventSearchResultDto {
    // Backend returns 'events' (index name), frontend uses 'event'
    return result && (result.type === 'event' || result.type === 'events');
  }

  onCardClick(result: GeneralResponseDto): void {
    this.cardClick.emit(result);
  }

  onPreviewClick(result: GeneralResponseDto): void {
    this.previewClick.emit(result);
  }

  getEventStatus(): { label: string; class: string; icon: string } {
    if (this.isHappening) {
      return { label: this.translate.instant('profile.header.happeningNow'), class: 'happening', icon: 'sensors' };
    }
    if (this.isPast) {
      return { label: this.translate.instant('profile.header.finished'), class: 'past', icon: 'event_busy' };
    }
    return { label: this.translate.instant('profile.header.comingSoon'), class: 'upcoming', icon: 'event_available' };
  }

  formatEventDate(dateStr: string | undefined): string {
    if (!dateStr) return '';

    // Handle ISO date format from backend (e.g., "2026-02-15T19:00:00")
    let date: Date;

    if (dateStr.includes('T')) {
      date = new Date(dateStr);
    } else {
      date = new Date(dateStr.replace(' ', 'T'));
    }

    if (isNaN(date.getTime())) {
      return dateStr;
    }

    return date.toLocaleDateString('pt-BR', {
      day: 'numeric',
      month: 'short',
      hour: '2-digit',
      minute: '2-digit'
    });
  }

  formatFullDate(dateStr: string | undefined): string {
    if (!dateStr) return '';

    let date: Date;

    if (dateStr.includes('T')) {
      date = new Date(dateStr);
    } else {
      date = new Date(dateStr.replace(' ', 'T'));
    }

    if (isNaN(date.getTime())) {
      return dateStr;
    }

    return date.toLocaleDateString('pt-BR', {
      weekday: 'long',
      day: 'numeric',
      month: 'long',
      year: 'numeric',
      hour: '2-digit',
      minute: '2-digit'
    });
  }
}
