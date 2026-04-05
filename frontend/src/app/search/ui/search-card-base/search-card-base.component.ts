import { Component, EventEmitter, Input, Output } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { AvatarComponent } from '../../../core/ui/avatar/avatar.component';
import { GeneralResponseDto } from '../../data-access/model/general-response.dto';
import { TranslateModule } from '@ngx-translate/core';
import { getEntityGradient } from '../../../shared/util/entity-style.util';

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
  @Input() entityColor = '#f99c57';
  @Input() showAlias = true;
  @Input() showEntityBadge = true;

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
      case 'places': return 'location_on';
      case 'events': return 'event';
      case 'activities':
      case 'activity': return 'local_activity';
      case 'persons': return 'person';
      case 'products': return 'inventory_2';
      case 'services': return ' room_service ';
      case 'announcements': return 'campaign';
      case 'service_provider':
      case 'service_providers': return 'handshake';
      default: return 'search';
    }
  }

  getEntityLabel(): string {
    switch (this.result?.type) {
      case 'place':
      case 'places': return 'search.card.type.place';
      case 'event':
      case 'events': return 'search.card.type.event';
      case 'activity':
      case 'activities': return 'search.card.type.activity';
      case 'person':
      case 'persons': return 'search.card.type.person';
      case 'product':
      case 'products': return 'search.card.type.product';
      case 'service':
      case 'services': return 'search.card.type.service';
      case 'announcement':
      case 'announcements': return 'search.card.type.announcement';
      case 'service_provider':
      case 'service_providers': return 'search.card.type.service_provider';
      default: return '';
    }
  }

  getPlaceholderGradient(): string {
    return getEntityGradient(this.result?.type);
  }
}
