import { Component, EventEmitter, inject, Input, Output } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { GeneralResponseDto, PlaceSearchResultDto, EventSearchResultDto, PersonSearchResultDto } from '../../data-access/model/general-response.dto';
import { NavigationService } from '../../../shared/data-access/navigation.service';
import { AvatarComponent } from '../../../core/ui/avatar/avatar.component';
import { TranslateModule } from '@ngx-translate/core';

/**
 * Featured/hero search result card for the primary result.
 * Larger display with prominent call-to-action.
 */
@Component({
  selector: 'app-search-featured-result-card',
  imports: [
    CommonModule,
    TranslateModule,
    MatIconModule,
    MatButtonModule,
    AvatarComponent
  ],
  templateUrl: './search-featured-result-card.component.html',
  styleUrl: './search-featured-result-card.component.css'
})
export class SearchFeaturedResultCardComponent {

  @Input() result!: GeneralResponseDto | undefined;
  @Output() previewClick = new EventEmitter<GeneralResponseDto>();

  private navigationService = inject(NavigationService);

  onClick(): void {
    this.navigationService.navigate(this.result?.aliasName as string);
  }

  onPreview(event: Event): void {
    event.stopPropagation();
    if (this.result) {
      this.previewClick.emit(this.result);
    }
  }

  get placeResult(): PlaceSearchResultDto | null {
    const type = this.result?.type;
    return (type === 'place' || type === 'places') ? this.result as PlaceSearchResultDto : null;
  }

  get eventResult(): EventSearchResultDto | null {
    const type = this.result?.type;
    return (type === 'event' || type === 'events') ? this.result as EventSearchResultDto : null;
  }

  get personResult(): PersonSearchResultDto | null {
    const type = this.result?.type;
    return (type === 'person' || type === 'persons') ? this.result as PersonSearchResultDto : null;
  }

  getEntityIcon(): string {
    switch (this.result?.type) {
      case 'place':
      case 'places': return 'location_on';
      case 'event':
      case 'events': return 'event';
      case 'person':
      case 'persons': return 'person';
      default: return 'search';
    }
  }

  getEntityLabel(): string {
    switch (this.result?.type) {
      case 'place':
      case 'places': return 'Lugar';
      case 'event':
      case 'events': return 'Evento';
      case 'person':
      case 'persons': return 'Pessoa';
      default: return '';
    }
  }

  formatEventDate(dateStr: string | undefined): string {
    if (!dateStr) return '';

    // Handle ISO date format from backend (e.g., "2026-02-15T19:00:00")
    let date: Date;

    // Try parsing as ISO string first
    if (dateStr.includes('T')) {
      date = new Date(dateStr);
    } else {
      // Try parsing other formats
      date = new Date(dateStr.replace(' ', 'T'));
    }

    // Check if date is valid
    if (isNaN(date.getTime())) {
      console.warn('Invalid date format:', dateStr);
      return dateStr; // Return original string if parsing fails
    }

    return date.toLocaleDateString('pt-BR', {
      day: 'numeric',
      month: 'short',
      hour: '2-digit',
      minute: '2-digit'
    });
  }
}
