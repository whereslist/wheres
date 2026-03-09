import { Component, Input } from '@angular/core';
import { GeneralResponseDto } from "../../data-access/model/general-response.dto";
import { MatIcon } from "@angular/material/icon";
import { NgOptimizedImage } from "@angular/common";

@Component({
  selector: 'app-search-suggestion-card',
  imports: [
    MatIcon,
    NgOptimizedImage
  ],
  templateUrl: './search-suggestion-card.component.html',
  styleUrl: './search-suggestion-card.component.css'
})
export class SearchSuggestionCardComponent {
  @Input() result!: GeneralResponseDto | undefined;

  getTypeIcon(): string {
    switch (this.result?.type) {
      case 'place':
      case 'places': return 'location_on';
      case 'event':
      case 'events': return 'event';
      case 'person':
      case 'persons': return 'person';
      case 'service':
      case 'services': return ' explore_outlined ';
      case 'product':
      case 'products': return 'shopping_bag';
      case 'announcement':
      case 'announcements': return 'campaign';
      default: return 'search';
    }
  }

  /**
   * Only entities with aliasName (places, events, persons) show the & prefix.
   * Services, products, and announcements use slugs, so aliasName will be null.
   */
  hasAliasName(): boolean {
    return !!this.result?.aliasName;
  }
}
