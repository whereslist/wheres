import { Component, EventEmitter, inject, Input, Output } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { GeneralResponseDto, PlaceSearchResultDto, EventSearchResultDto, PersonSearchResultDto } from '../../data-access/model/general-response.dto';
import { NavigationService } from '../../../shared/data-access/navigation.service';
import { AvatarComponent } from '../../../core/ui/avatar/avatar.component';

/**
 * Featured/hero search result card for the primary result.
 * Larger display with prominent call-to-action.
 */
@Component({
  selector: 'app-search-featured-result-card',
  standalone: true,
  imports: [
    CommonModule,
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
    return this.result?.type === 'place' ? this.result as PlaceSearchResultDto : null;
  }

  get eventResult(): EventSearchResultDto | null {
    return this.result?.type === 'event' ? this.result as EventSearchResultDto : null;
  }

  get personResult(): PersonSearchResultDto | null {
    return this.result?.type === 'person' ? this.result as PersonSearchResultDto : null;
  }

  getEntityIcon(): string {
    switch (this.result?.type) {
      case 'place': return 'location_on';
      case 'event': return 'event';
      case 'person': return 'person';
      default: return 'search';
    }
  }

  getEntityLabel(): string {
    switch (this.result?.type) {
      case 'place': return 'Lugar';
      case 'event': return 'Evento';
      case 'person': return 'Pessoa';
      default: return '';
    }
  }

  formatEventDate(dateStr: string | undefined): string {
    if (!dateStr) return '';
    const date = new Date(dateStr);
    return date.toLocaleDateString('pt-BR', {
      day: 'numeric',
      month: 'short',
      hour: '2-digit',
      minute: '2-digit'
    });
  }
}
