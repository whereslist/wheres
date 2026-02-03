import { Component, EventEmitter, Input, Output } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatIconModule } from '@angular/material/icon';
import { PlaceSearchResultDto, GeneralResponseDto } from '../../data-access/model/general-response.dto';
import { SearchCardBaseComponent } from '../search-card-base/search-card-base.component';

/**
 * Place-specific search card with warm, location-focused aesthetic.
 * Uses orange/amber color scheme for places (Airbnb-inspired).
 */
@Component({
  selector: 'app-place-search-card',
  standalone: true,
  imports: [
    CommonModule,
    MatIconModule,
    SearchCardBaseComponent
  ],
  templateUrl: './place-search-card.component.html',
  styleUrl: './place-search-card.component.css'
})
export class PlaceSearchCardComponent {
  @Input() result!: PlaceSearchResultDto | GeneralResponseDto;
  @Input() compact = false;
  @Input() showPreview = true;
  
  @Output() cardClick = new EventEmitter<GeneralResponseDto>();
  @Output() previewClick = new EventEmitter<GeneralResponseDto>();

  // Warm orange color for places (Airbnb-inspired)
  placeColor = '#FF5A5F';

  get placeResult(): PlaceSearchResultDto | null {
    return this.isPlaceResult(this.result) ? this.result : null;
  }

  private isPlaceResult(result: any): result is PlaceSearchResultDto {
    // Backend returns 'places' (index name), frontend uses 'place'
    return result && (result.type === 'place' || result.type === 'places');
  }

  onCardClick(result: GeneralResponseDto): void {
    this.cardClick.emit(result);
  }

  onPreviewClick(result: GeneralResponseDto): void {
    this.previewClick.emit(result);
  }

  getRatingStars(): number[] {
    const rating = this.placeResult?.rating || 0;
    return Array(5).fill(0).map((_, i) => i < Math.floor(rating) ? 1 : 0);
  }

  getFormattedRating(): string {
    const rating = this.placeResult?.rating;
    return rating ? rating.toFixed(1) : '';
  }
}
