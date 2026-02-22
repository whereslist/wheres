import { Component, EventEmitter, Input, Output } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { AvatarComponent } from '../../../core/ui/avatar/avatar.component';
import { GeneralResponseDto } from '../../data-access/model/general-response.dto';
import { TranslateModule } from '@ngx-translate/core';

/**
 * Base card component combining Google/Airbnb aesthetics.
 * Supports expandable preview (like Google Maps) instead of modal.
 */
@Component({
  selector: 'app-search-card-base',
  imports: [
    CommonModule,
    TranslateModule,
    MatIconModule,
    MatButtonModule,
    AvatarComponent
  ],
  templateUrl: './search-card-base.component.html',
  styleUrl: './search-card-base.component.css'
})
export class SearchCardBaseComponent {
  @Input() result!: GeneralResponseDto;
  @Input() showPreviewButton = true;
  @Input() compact = false;
  @Input() entityColor = '#f99c57'; // Default Wheres orange, customized per entity

  @Output() cardClick = new EventEmitter<GeneralResponseDto>();
  @Output() previewClick = new EventEmitter<GeneralResponseDto>();
  @Output() expandToggle = new EventEmitter<boolean>();

  isHovered = false;
  isExpanded = false;

  onCardClick(): void {
    if (!this.isExpanded) {
      this.cardClick.emit(this.result);
    }
  }

  onPreviewClick(event: Event): void {
    event.stopPropagation();
    this.isExpanded = !this.isExpanded;
    this.expandToggle.emit(this.isExpanded);
  }

  onMouseEnter(): void {
    this.isHovered = true;
  }

  onMouseLeave(): void {
    this.isHovered = false;
  }

  closeExpanded(event: Event): void {
    event.stopPropagation();
    this.isExpanded = false;
    this.expandToggle.emit(false);
  }

  navigateToProfile(event: Event): void {
    event.stopPropagation();
    this.cardClick.emit(this.result);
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
}
