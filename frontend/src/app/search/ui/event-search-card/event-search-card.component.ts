import { Component, EventEmitter, Input, Output } from '@angular/core';
import { CommonModule, DatePipe } from '@angular/common';
import { MatIconModule } from '@angular/material/icon';
import { EventSearchResultDto, GeneralResponseDto } from '../../data-access/model/general-response.dto';
import { SearchCardBaseComponent } from '../search-card-base/search-card-base.component';

/**
 * Event-specific search card with date and venue information.
 * Styled with Airbnb aesthetics focusing on event details.
 */
@Component({
  selector: 'app-event-search-card',
  standalone: true,
  imports: [
    CommonModule,
    MatIconModule,
    SearchCardBaseComponent,
    DatePipe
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

  get eventResult(): EventSearchResultDto | null {
    return this.isEventResult(this.result) ? this.result : null;
  }

  private isEventResult(result: any): result is EventSearchResultDto {
    return result && result.type === 'event';
  }

  onCardClick(result: GeneralResponseDto): void {
    this.cardClick.emit(result);
  }

  onPreviewClick(result: GeneralResponseDto): void {
    this.previewClick.emit(result);
  }

  getEventStatus(): { label: string; class: string } {
    if (this.eventResult?.isHappening) {
      return { label: 'Acontecendo agora', class: 'happening' };
    }
    if (this.eventResult?.isPast) {
      return { label: 'Encerrado', class: 'past' };
    }
    return { label: 'Em breve', class: 'upcoming' };
  }

  formatEventDate(dateStr: string | undefined): string {
    if (!dateStr) return '';
    const date = new Date(dateStr);
    return date.toLocaleDateString('pt-BR', {
      day: 'numeric',
      month: 'short',
      year: 'numeric',
      hour: '2-digit',
      minute: '2-digit'
    });
  }
}
