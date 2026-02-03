import { Component, EventEmitter, Input, Output } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { AvatarComponent } from '../../../core/ui/avatar/avatar.component';
import { GeneralResponseDto } from '../../data-access/model/general-response.dto';

/**
 * Base card component with Airbnb-style aesthetics.
 * Implements Single Responsibility Principle - handles only base card display logic.
 */
@Component({
  selector: 'app-search-card-base',
  standalone: true,
  imports: [
    CommonModule,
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
  
  @Output() cardClick = new EventEmitter<GeneralResponseDto>();
  @Output() previewClick = new EventEmitter<GeneralResponseDto>();

  isHovered = false;

  onCardClick(): void {
    this.cardClick.emit(this.result);
  }

  onPreviewClick(event: Event): void {
    event.stopPropagation();
    this.previewClick.emit(this.result);
  }

  onMouseEnter(): void {
    this.isHovered = true;
  }

  onMouseLeave(): void {
    this.isHovered = false;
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
