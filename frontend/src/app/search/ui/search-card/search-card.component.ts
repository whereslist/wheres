import { Component, EventEmitter, Input, Output } from '@angular/core';
import { CommonModule } from '@angular/common';
import { GeneralResponseDto } from '../../data-access/model/general-response.dto';
import { PlaceSearchCardComponent } from '../place-search-card/place-search-card.component';
import { EventSearchCardComponent } from '../event-search-card/event-search-card.component';
import { PersonSearchCardComponent } from '../person-search-card/person-search-card.component';
import { SearchCardBaseComponent } from '../search-card-base/search-card-base.component';
import { ProductSearchCardComponent } from '../product-search-card/product-search-card.component';
import { ServiceSearchCardComponent } from '../service-search-card/service-search-card.component';
import { AnnouncementSearchCardComponent } from '../announcement-search-card/announcement-search-card.component';
import { ServiceProviderSearchCardComponent } from '../service-provider-search-card/service-provider-search-card.component';
import { ActivitySearchCardComponent } from '../activity-search-card/activity-search-card.component';

/**
 * Unified search card that automatically selects the appropriate card type
 * based on the entity type. Implements Open/Closed Principle - open for extension,
 * closed for modification.
 */
@Component({
  selector: 'app-search-card',
  imports: [
    CommonModule,
    PlaceSearchCardComponent,
    EventSearchCardComponent,
    ActivitySearchCardComponent,
    PersonSearchCardComponent,
    ProductSearchCardComponent,
    ServiceSearchCardComponent,
    AnnouncementSearchCardComponent,
    ServiceProviderSearchCardComponent,
    SearchCardBaseComponent
  ],
  templateUrl: './search-card.component.html',
  styleUrl: './search-card.component.css'
})
export class SearchCardComponent {
  @Input() result!: GeneralResponseDto;
  @Input() compact = false;
  @Input() showPreview = true;
  @Input() showEntityBadge = false;

  @Output() cardClick = new EventEmitter<GeneralResponseDto>();
  @Output() previewClick = new EventEmitter<GeneralResponseDto>();

  /**
   * Normalizes the entity type from backend (which returns index names like 'places')
   * to singular form ('place') used by frontend components.
   */
  get normalizedType(): string {
    const type = this.result?.type?.toLowerCase();
    if (!type) return '';

    // Normalize plural to singular
    const typeMap: Record<string, string> = {
      'places': 'place',
      'events': 'event',
      'activities': 'activity',
      'persons': 'person',
      'products': 'product',
      'services': 'service',
      'announcements': 'announcement',
      'service_providers': 'service_provider'
    };

    return typeMap[type] || type;
  }

  onCardClick(result: GeneralResponseDto): void {
    this.cardClick.emit(result);
  }

  onPreviewClick(result: GeneralResponseDto): void {
    this.previewClick.emit(result);
  }
}
