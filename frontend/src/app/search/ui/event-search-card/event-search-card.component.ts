import { Component, EventEmitter, inject, Input, Output } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatIconModule } from '@angular/material/icon';
import { EventSearchResultDto, GeneralResponseDto } from '../../data-access/model/general-response.dto';
import { SearchCardBaseComponent } from '../search-card-base/search-card-base.component';
import { TranslateModule, TranslateService } from "@ngx-translate/core";
import { LocalStorageService } from '../../../shared/data-access/local-storage.service';

/**
 * Event-specific search card with date and venue information.
 * Uses purple/violet theme for events - festive and distinctive.
 */
@Component({
  selector: 'app-event-search-card',
  imports: [
    CommonModule,
    TranslateModule,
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
  @Input() showEntityBadge = false;

  @Output() cardClick = new EventEmitter<GeneralResponseDto>();
  @Output() previewClick = new EventEmitter<GeneralResponseDto>();

  private translate = inject(TranslateService);
  private localStorageService = inject(LocalStorageService);

  private get locale(): string {
    return this.localStorageService.getItem('ws_lang') ||
      (navigator.languages ? navigator.languages[0] : navigator.language) ||
      'pt-BR';
  }

  private parseDate(dateStr: string): Date {
    return new Date(dateStr.includes('T') ? dateStr : dateStr.replace(' ', 'T'));
  }

  // Laranja Wheres para eventos — energia, calor, festa
  eventColor = '#f99c57';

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

  get eventType(): string | undefined {
    return (this.result as GeneralResponseDto)?.eventType;
  }

  get tags(): string[] | undefined {
    return (this.result as GeneralResponseDto)?.tags;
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
    const date = this.parseDate(dateStr);
    if (isNaN(date.getTime())) return dateStr;
    return new Intl.DateTimeFormat(this.locale, {
      day: 'numeric',
      month: 'short',
      hour: '2-digit',
      minute: '2-digit'
    }).format(date);
  }

  getPosterDay(dateStr: string): string {
    const date = this.parseDate(dateStr);
    return isNaN(date.getTime()) ? '' : date.getDate().toString().padStart(2, '0');
  }

  getPosterMonth(dateStr: string): string {
    const date = this.parseDate(dateStr);
    if (isNaN(date.getTime())) return '';
    return new Intl.DateTimeFormat(this.locale, { month: 'short' })
      .format(date).replace('.', '').toUpperCase();
  }

  formatFullDate(dateStr: string | undefined): string {
    if (!dateStr) return '';
    const date = this.parseDate(dateStr);
    if (isNaN(date.getTime())) return dateStr;
    return new Intl.DateTimeFormat(this.locale, {
      weekday: 'long',
      day: 'numeric',
      month: 'long',
      year: 'numeric',
      hour: '2-digit',
      minute: '2-digit'
    }).format(date);
  }
}
